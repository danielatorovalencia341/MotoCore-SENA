"""Recorrido reproducible por la interfaz de MotoCore en un dispositivo exclusivo."""
import argparse
import datetime
import json
import pathlib
import re
import secrets
import subprocess
import time
import urllib.error
import urllib.request
import uuid
import xml.etree.ElementTree as ET
from zoneinfo import ZoneInfo

parser = argparse.ArgumentParser()
parser.add_argument("--adb", default="adb")
parser.add_argument("--results", required=True, type=pathlib.Path)
parser.add_argument("--serial", default="emulator-5554")
parser.add_argument("--solo-formularios", action="store_true")
args = parser.parse_args()
PACKAGE = "com.motocore.mobile"
BASE = "https://motocore-sena.onrender.com/api"
BOGOTA = ZoneInfo("America/Bogota")
email = f"qa-ga9-movil-{uuid.uuid4().hex[:12]}@example.com"
password = secrets.token_hex(17)
plate = "QA" + uuid.uuid4().hex[:6].upper()
day = datetime.datetime.now(BOGOTA).date()
results = {}
account_created = False
cleanup = []
last_dump = []
args.results.joinpath("capturas", "movil").mkdir(parents=True, exist_ok=True)
args.results.joinpath("reportes").mkdir(parents=True, exist_ok=True)


def stamp():
    return datetime.datetime.now(BOGOTA).isoformat(timespec="seconds")


def adb(*parts, binary=False):
    proc = subprocess.run([args.adb, "-s", args.serial, *parts], capture_output=True, timeout=55)
    if proc.returncode:
        safe = " ".join(parts[:2])
        if parts[:2] == ("shell", "uiautomator"):
            safe += " / " + (proc.stdout + proc.stderr).decode("utf-8", "replace").strip()[:240]
        raise RuntimeError(f"ADB falló al ejecutar {safe}: código {proc.returncode}")
    return proc.stdout if binary else proc.stdout.decode("utf-8", "replace")


def gesture(*parts):
    adb("shell", "input", *map(str, parts))
    time.sleep(0.2)


def dump():
    global last_dump
    path = "/data/local/tmp/motocore-qa-window.xml"
    for _ in range(5):
        try:
            adb("shell", "rm", "-f", path)
            adb("shell", "uiautomator", "dump", "--compressed", path)
            xml = adb("shell", "cat", path)
            last_dump = list(ET.fromstring(xml).iter("node"))
            if last_dump:
                return last_dump
        except (RuntimeError, ET.ParseError) as error:
            last_error = error
        time.sleep(1.2)
    raise RuntimeError(f"No se pudo leer la jerarquía de Android: {last_error}")


def center(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
    return (x1 + x2) // 2, (y1 + y2) // 2


def by_text(label):
    return lambda n: n.get("text", "").strip().casefold() == label.casefold()


def by_id(label):
    return lambda n: n.get("resource-id", "") == f"{PACKAGE}:id/{label}"


def by_snippet(label, class_name=None):
    return lambda n: label.casefold() in n.get("text", "").casefold() and (
        class_name is None or n.get("class") == class_name
    )


def find(predicate, description, scans=5):
    for _ in range(scans):
        for node in dump():
            if predicate(node):
                return node
        time.sleep(.35)
    status = next((n.get("text", "") for n in last_dump
                   if n.get("resource-id", "").endswith("/authStatusMessage")), "")
    diagnostic = status.replace(email, "[correo QA]") or "sin mensaje de autenticación"
    raise AssertionError(f"No apareció {description}. Estado de acceso: {diagnostic}")


def click(predicate, description):
    gesture("tap", *center(find(predicate, description)))


def button(label):
    click(lambda n: by_text(label)(n) and n.get("class") in ("android.widget.Button", "android.widget.TextView"),
          f"control «{label}»")


def control(label):
    click(by_id(label), label)


def keyboard_close():
    keyboard = adb("shell", "dumpsys", "input_method")
    if re.search(r"mInputShown=true", keyboard):
        gesture("keyevent", "KEYCODE_BACK")


def fill_node(node, value):
    gesture("tap", *center(node))
    adb("shell", "input", "keyevent", "KEYCODE_MOVE_END")
    length = 48 if node.get("password") == "true" else len(node.get("text", ""))
    if length:
        adb("shell", "input", "keyevent", *(["KEYCODE_DEL"] * length))
    if value:
        adb("shell", "input", "text", value.replace(" ", "%s"))
    keyboard_close()


def field(resource_id, value):
    fill_node(find(by_id(resource_id), resource_id), value)


def edit_fields(values):
    for index, value in values.items():
        nodes = [n for n in dump() if n.get("class") == "android.widget.EditText"]
        if len(nodes) <= index:
            raise AssertionError(f"Campo #{index + 1} fuera de la ventana")
        fill_node(nodes[index], value)


def capture(name):
    path = args.results / "capturas" / "movil" / f"{name}.png"
    image = adb("exec-out", "screencap", "-p", binary=True)
    if not image.startswith(b"\x89PNG\r\n\x1a\n"):
        raise RuntimeError("Android no entregó una captura PNG")
    path.write_bytes(image)
    return str(path.relative_to(args.results))


def swipe(up=True):
    root = dump()[0]
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", root.get("bounds", "")))
    start, end = (0.79, 0.21) if up else (0.23, 0.80)
    gesture("swipe", (x1 + x2) // 2, y1 + int((y2 - y1) * start),
            (x1 + x2) // 2, y1 + int((y2 - y1) * end), 430)


def scroll_to(predicate, label):
    for _ in range(7):
        for node in dump():
            if predicate(node):
                return node
        swipe()
    raise AssertionError(f"No se pudo alcanzar «{label}» con desplazamiento")


def home_top():
    for _ in range(3):
        if any(by_id("logoutButton")(n) for n in dump()):
            return
        swipe(up=False)


def module(name):
    home_top()
    gesture("tap", *center(scroll_to(
        lambda n: by_text(name)(n) and n.get("class") == "android.widget.Button", name,
    )))
    find(by_text("Nuevo"), "diálogo de listado")


def reopen():
    adb("shell", "am", "force-stop", PACKAGE)
    adb("shell", "am", "start", "-W", "-n", f"{PACKAGE}/.MainActivity")
    time.sleep(1.5)


def login(secret):
    field("emailInput", email)
    field("passwordInput", secret)
    control("authButton")


def start_case(cid):
    results[cid] = {"fecha": stamp(), "sustentos": [], "pasos": []}
    print(f"{cid} inicia {results[cid]['fecha']}", flush=True)


def step(cid, name, shot=None):
    row = results[cid]
    row["pasos"].append(name)
    if shot:
        row["sustentos"].append(capture(f"{cid}-{shot}"))
    print(f"{cid} {name}", flush=True)


def finish(cid, status, observed):
    row = results[cid]
    row.update(resultado=status, salida=observed, fin=stamp())
    print(f"{cid} {status}: {observed}", flush=True)


def record_failure(cid, error):
    message = str(error).replace(email, "[correo QA]").replace(password, "[secreto]")
    try:
        results[cid]["sustentos"].append(capture(f"{cid}-ultimo-estado"))
    except RuntimeError:
        pass
    finish(cid, "En seguimiento", message)
    results[cid]["ejecucion"] = "Bloqueado"


def find_record(snippet):
    return find(by_snippet(snippet, "android.widget.Button"), "registro sintético en el listado")


def open_record(snippet):
    gesture("tap", *center(find_record(snippet)))
    find(by_text("Gestionar registro"), "menú de gestión")


def validate_text(node, *values):
    text = node.get("text", "")
    if not all(value.casefold() in text.casefold() for value in values):
        raise AssertionError("El listado no mostró todos los valores esperados")


def remove_record(cid, snippet):
    open_record(snippet)
    click(by_text("Eliminar"), "opción de eliminación")
    find(by_text("Confirmar eliminación"), "confirmación")
    button("Eliminar")
    find(by_text("Sin registros."), "listado vacío después de eliminar")
    step(cid, "Registro eliminado y lista vacía", "03-eliminado")
    button("Cerrar")


def resource(cid, name, initial, original, edit, final, assert_initial=(), assert_final=(), check=False):
    start_case(cid)
    module(name)
    button("Nuevo")
    edit_fields(initial)
    button("Guardar")
    validate_text(find_record(original), *assert_initial)
    step(cid, "Creación y consulta confirmadas en la interfaz", "01-creado")
    open_record(original)
    click(by_text("Editar"), "opción Editar")
    edit_fields(edit)
    if check:
        click(by_text("Completado"), "casilla Completado")
    button("Guardar")
    validate_text(find_record(final), *assert_final)
    reopen()
    find(by_id("logoutButton"), "sesión conservada al reabrir")
    module(name)
    validate_text(find_record(final), *assert_final)
    step(cid, "Edición persistió después de detener y reabrir MotoCore", "02-persistencia")
    remove_record(cid, final)
    finish(cid, "Aprobado", "Alta, consulta, edición, persistencia al reabrir y eliminación observadas.")


def request(method, path, token=None, body=None):
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    if body is not None:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(BASE + path, method=method, headers=headers,
                                 data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            raw = response.read()
            return response.status, json.loads(raw) if raw else None
    except urllib.error.HTTPError as error:
        return error.code, None


def cleanup_qa():
    if not account_created:
        return
    try:
        status, data = request("POST", "/auth/login", body={"email": email, "password": password})
        if status != 200 or not data or not data.get("accessToken"):
            cleanup.append({"accion": "Verificación final de cuenta propia", "http": status})
            return
        token = data["accessToken"]
        for path, child in (("/providers", None), ("/motorcycles", ("expenses", "trips", "reminders", "maintenance"))):
            status, rows = request("GET", path, token)
            cleanup.append({"accion": f"Consulta QA {path}", "http": status, "cantidad": len(rows or [])})
            for row in rows or []:
                if path == "/motorcycles" and row.get("plate") != plate:
                    continue
                if path == "/providers" and row.get("name") not in ("Taller QA", "Taller actualizado"):
                    continue
                item = f"{path}/{row['id']}"
                for kind in child or ():
                    collection = f"{item}/{kind}"
                    _, nested = request("GET", collection, token)
                    for entry in nested or []:
                        code, _ = request("DELETE", f"{collection}/{entry['id']}", token)
                        cleanup.append({"accion": f"Limpieza de {kind}", "http": code})
                code, _ = request("DELETE", item, token)
                cleanup.append({"accion": f"Limpieza de {path}", "http": code})
    except Exception as error:
        cleanup.append({"error": type(error).__name__})


def contrast():
    cid = "M010"
    start_case(cid)
    for index, (name, entry) in enumerate([
        ("Alta de motocicleta", "addMotorcycleButton"),
        ("Alta de mantenimiento", "addMaintenanceButton"),
        ("Gestionar motocicletas", None), ("Gestionar mantenimientos", None),
        ("Gastos y combustible", None), ("Recorridos", None),
        ("Recordatorios", None), ("Proveedores", None),
    ], 1):
        home_top()
        if entry:
            node = scroll_to(by_id(entry), entry)
            gesture("tap", *center(node))
        else:
            module(name)
            button("Nuevo")
        form = find(lambda n: n.get("class") == "android.widget.EditText", "campo del formulario")
        step(cid, f"{name}: formulario abierto", f"{index:02}-formulario")
        gesture("tap", *center(form))
        time.sleep(.7)
        step(cid, f"{name}: teclado mostrado", f"{index:02}-teclado")
        swipe()
        step(cid, f"{name}: desplazamiento con teclado", f"{index:02}-desplazado")
        keyboard_close()
        find(by_text("Guardar"), "botón Guardar")
        button("Guardar")
        step(cid, f"{name}: validación de campos comprometidos", f"{index:02}-validacion")
        if any(by_text("Aceptar")(n) for n in dump()):
            button("Aceptar")
        button("Cancelar")
        if not entry:
            button("Cerrar")
    finish(cid, "En seguimiento", "Formularios observados. Falta dictamen visual y medición de contraste.")


try:
    if args.solo_formularios:
        start_case("M010")
        code, data = request("POST", "/auth/register", body={
            "fullName": "MotoCore QA GA9", "email": email, "password": password,
        })
        account_created = code == 201
        if not account_created or not data or not data.get("accessToken"):
            raise AssertionError(f"Preparación de la cuenta QA: HTTP {code}")
        code, _ = request("POST", "/motorcycles", data["accessToken"], {
            "brand": "Yamaha", "model": "FZ QA", "modelYear": 2026,
            "plate": plate, "odometerKm": 12500,
        })
        if code != 201:
            raise AssertionError(f"Preparación de la motocicleta QA: HTTP {code}")
        reopen()
        login(password)
        find(by_snippet("Yamaha FZ QA"), "motocicleta sintética en el APK HTTPS", scans=9)
        contrast()
        raise SystemExit(0)

    reopen()
    start_case("M001")
    control("switchAuthButton")
    field("fullNameInput", "MotoCore QA GA9")
    field("emailInput", email)
    field("passwordInput", password)
    control("authButton")
    time.sleep(2)
    find(by_id("logoutButton"), "garaje después de crear cuenta", scans=9)
    account_created = True
    step("M001", "Registro aceptado y garaje visible", "01-registro")
    control("logoutButton")
    if any(by_id("fullNameInput")(n) for n in dump()):
        control("switchAuthButton")
    login(password)
    find(by_id("logoutButton"), "garaje después de inicio de sesión")
    step("M001", "Inicio de sesión válido después de cerrar sesión", "02-login")
    control("logoutButton")
    login(secrets.token_hex(12))
    message = find(by_id("authStatusMessage"), "mensaje de credenciales")
    for _ in range(8):
        if message.get("text", "").strip():
            break
        time.sleep(.4)
        message = find(by_id("authStatusMessage"), "mensaje de credenciales")
    observed = message.get("text", "")
    if not re.search("credencial|incorrect|inválid", observed, re.IGNORECASE):
        raise AssertionError("La app no mostró un rechazo de credenciales verificable: " + observed)
    step("M001", "Credenciales incorrectas rechazadas", "03-clave-incorrecta")
    finish("M001", "Aprobado", "Registro, inicio válido y rechazo de credenciales observados.")
    login(password)
    find(by_id("logoutButton"), "garaje para CRUD")

    start_case("M002")
    control("addMotorcycleButton")
    for ident, value in (("brandInput", "Yamaha"), ("modelInput", "FZ"), ("yearInput", "2026"),
                         ("plateInput", plate), ("odometerInput", "12500")):
        field(ident, value)
    button("Guardar")
    find(by_snippet("Yamaha FZ"), "moto Yamaha FZ")
    step("M002", "Alta Yamaha FZ 2026 y consulta en garaje", "01-alta")
    module("Gestionar motocicletas")
    open_record(plate)
    click(by_text("Editar"), "opción Editar")
    edit_fields({1: "FZ QA", 4: "12600"})
    button("Guardar")
    validate_text(find_record(plate), "FZ QA", "12600")
    reopen()
    find(by_snippet("Yamaha FZ QA"), "modelo editado tras reabrir")
    find(by_snippet("12600 km"), "kilometraje editado tras reabrir")
    step("M002", "Modelo y kilometraje persistieron al reabrir", "02-persistencia")

    try:
        contrast()
    except (AssertionError, RuntimeError, ET.ParseError) as error:
        record_failure("M010", error)
        reopen()

    flows = [
        ("M003", "Gestionar mantenimientos", {0:"Aceite",1:"Cambio inicial",3:"12500",4:"50000"},
         "Cambio inicial", {1:"Cambio actualizado",4:"55000"}, "Cambio actualizado",
         ("Aceite","50000"), ("Aceite","55000")),
        ("M004", "Gastos y combustible", {0:"Combustible",1:"Gasolina",3:"32000"}, "Gasolina",
         {3:"35000"}, "Gasolina", ("Combustible","32000"), ("Combustible","35000")),
        ("M005", "Recorridos", {0:"Pereira",1:"Dosquebradas",3:"10",4:"30"}, "Dosquebradas",
         {1:"Destino QA",4:"45"}, "Destino QA", ("Pereira","10","30"), ("Pereira","45")),
        ("M006", "Recordatorios", {0:"Aceite",1:(day + datetime.timedelta(days=25)).isoformat(),2:"15000"},
         "Aceite", {}, "Aceite", ("15000","Completado: No"), ("15000","Completado: Sí")),
        ("M007", "Proveedores", {0:"Taller QA",1:"Mecanica",2:"0000000",3:"Calle 1 QA"}, "Taller QA",
         {0:"Taller actualizado"}, "Taller actualizado", ("0000000","Calle 1 QA"), ("0000000","Calle 1 QA")),
    ]
    for flow in flows:
        cid = flow[0]
        try:
            resource(*flow, check=cid == "M006")
        except (AssertionError, RuntimeError, ET.ParseError) as error:
            record_failure(cid, error)
            reopen()

    try:
        module("Gestionar motocicletas")
        remove_record("M002", plate)
        finish("M002", "Aprobado", "Alta, modelo y kilometraje editados y persistidos, y eliminación confirmada.")
    except (AssertionError, RuntimeError, ET.ParseError) as error:
        record_failure("M002", error)

    start_case("M008")
    home_top()
    gesture("tap", *center(scroll_to(by_text("Mi perfil"), "Mi perfil")))
    find(by_snippet(email), "correo propio en perfil")
    find(by_snippet("MotoCore QA GA9"), "nombre propio en perfil")
    step("M008", "Perfil contiene nombre y correo de la cuenta QA", "01-perfil")
    button("Cerrar")
    home_top()
    control("logoutButton")
    reopen()
    find(by_id("authButton"), "panel de acceso después de reabrir")
    if any(by_id("logoutButton")(n) for n in dump()):
        raise AssertionError("El garaje se restauró después de cerrar sesión")
    step("M008", "Sesión anterior ausente al reabrir", "02-cierre")
    finish("M008", "Aprobado", "Perfil propio y desaparición de la sesión tras cierre y reapertura.")
except (AssertionError, RuntimeError, ET.ParseError, subprocess.TimeoutExpired, urllib.error.URLError) as error:
    if isinstance(error, subprocess.TimeoutExpired):
        error = RuntimeError("ADB excedió el tiempo de espera")
    pending = [key for key, value in results.items() if "resultado" not in value]
    for cid in pending:
        record_failure(cid, error)
finally:
    cleanup_qa()
    report = {"fecha": stamp(), "cuenta_sintetica_detectada": account_created, "limpieza": cleanup, "casos": results}
    args.results.joinpath("reportes", "Manual_Android.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8",
    )
