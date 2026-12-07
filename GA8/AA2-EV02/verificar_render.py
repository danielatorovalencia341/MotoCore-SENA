"""Pruebas funcionales de API desplegada; sin credenciales ni datos personales en el reporte."""
import json, urllib.request, urllib.error, uuid, secrets, datetime, pathlib, sys, time
BASE="https://motocore-sena.onrender.com/api"
rows=[]
token=None
created=[]
uid=uuid.uuid4().hex
email="qa-"+uid+"@example.com"
password=secrets.token_urlsafe(24)
today=datetime.date.today().isoformat()
account_created=False
def call(method,path,body=None,auth=True,timeout=35):
    headers={"Accept":"application/json"}
    if body is not None: headers["Content-Type"]="application/json"
    if auth and token: headers["Authorization"]="Bearer "+token
    req=urllib.request.Request(BASE+path,data=None if body is None else json.dumps(body).encode(),headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=timeout) as resp:
            raw=resp.read()
            return resp.status,json.loads(raw) if raw else None
    except urllib.error.HTTPError as exc:
        return exc.code,None
def check(name,method,path,expected,body=None,auth=True,predicate=None,timeout=35):
    try:
        status,data=call(method,path,body,auth,timeout)
        passed=status in expected and (predicate is None or predicate(data))
        rows.append({"prueba":name,"metodo":method,"ruta":path,"http":status,"resultado":"APROBADA" if passed else "FALLIDA"})
        print(name,status,rows[-1]["resultado"],flush=True)
        return data if passed else None
    except Exception as exc:
        rows.append({"prueba":name,"metodo":method,"ruta":path,"http":None,"resultado":"FALLIDA","error":type(exc).__name__})
        print(name,type(exc).__name__,flush=True)
        return None
def crud(label,path,body,edit,check_get=True):
    data=check(label+" crear","POST",path,[201],body,predicate=lambda d:isinstance(d,dict) and "id" in d)
    if data is None: return None
    ident=data["id"]; detail=path+"/"+str(ident)
    created.append((label,detail))
    check(label+" consultar","GET",path,[200],predicate=lambda d:isinstance(d,list) and any(str(x.get("id"))==str(ident) for x in d))
    check(label+" editar","PUT",detail,[200],dict(body,**edit),predicate=lambda d:isinstance(d,dict) and all(str(d.get(k))==str(v) for k,v in edit.items()))
    return ident
try:
    check("Disponibilidad Render","GET","/health",[200],auth=False,predicate=lambda d:d.get("status")=="ok",timeout=120)
    check("Acceso sin token rechazado","GET","/motorcycles",[401,403],auth=False)
    auth=check("Registro cuenta QA","POST","/auth/register",[201],{"fullName":"MotoCore QA","email":email,"password":password},False,lambda d:isinstance(d,dict) and bool(d.get("accessToken")))
    if auth:
        account_created=True;token=auth["accessToken"]
        login=check("Inicio de sesion","POST","/auth/login",[200],{"email":email,"password":password},False,lambda d:isinstance(d,dict) and bool(d.get("accessToken")))
        if login:token=login["accessToken"]
        check("Perfil","GET","/profile",[200],predicate=lambda d:d.get("email")==email)
        moto=crud("Motocicleta","/motorcycles",{"brand":"QA","model":"MotoCore","modelYear":2026,"plate":"QA"+uid[:8].upper(),"odometerKm":1000},{"model":"MotoCore QA"})
        if moto is not None:
            path="/motorcycles/"+str(moto)
            crud("Mantenimiento",path+"/maintenance",{"category":"QA","description":"Prueba aislada","serviceDate":today,"odometerKm":1000,"cost":50000},{"description":"Prueba actualizada"})
            crud("Gasto",path+"/expenses",{"category":"Combustible","description":"Prueba aislada","expenseDate":today,"amount":25000},{"description":"Prueba actualizada"})
            crud("Recorrido",path+"/trips",{"origin":"Origen QA","destination":"Destino QA","tripDate":today,"distanceKm":12,"durationMinutes":30},{"destination":"Destino actualizado"})
            crud("Recordatorio",path+"/reminders",{"title":"QA","dueDate":today,"dueOdometerKm":1200,"completed":False},{"title":"QA actualizado"})
        crud("Proveedor","/providers",{"name":"QA","service":"Mantenimiento","phone":"0000000","address":"Direccion de prueba"},{"name":"QA actualizado"})
finally:
    for label,path in reversed(created):
        check(label+" eliminar","DELETE",path,[204])
    summary={"servidor":BASE,"fecha_utc":datetime.datetime.now(datetime.timezone.utc).isoformat(),"cuenta_QA_creada":account_created,"nota":"Cuenta sintetica exclusiva para pruebas; no existe ruta documentada de eliminacion de cuenta. Se intenta eliminar cada registro de prueba. No se accede a datos de usuarios existentes.","pruebas":rows,"aprobadas":sum(x["resultado"]=="APROBADA" for x in rows),"fallidas":sum(x["resultado"]=="FALLIDA" for x in rows)}
    pathlib.Path("evidencia").mkdir(exist_ok=True)
    pathlib.Path("evidencia/Resultados_Render.json").write_text(json.dumps(summary,ensure_ascii=False,indent=2),encoding="utf-8")
if summary["fallidas"] or not account_created:sys.exit(1)
