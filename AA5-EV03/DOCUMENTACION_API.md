# MotoCore — documentación de servicios REST

GA7-220501096-AA5-EV03 | Daniela Toro Valencia | SENA ADSO

## Ejecución local
Java 17 y Maven. Desde `motocore-api`: `mvn -B verify`. Para iniciar, configurar JWT_SECRET con 32 bytes aleatorios codificados en Base64. En CMD: `for /f %i in ('powershell -NoProfile -Command "[Convert]::ToBase64String([byte[]](1..32 | ForEach-Object { Get-Random -Maximum 256 }))"') do set JWT_SECRET=%i` (solo para práctica local). Luego `java -jar target/motocore-api-1.0.0.jar`. Base: `http://localhost:8080`. H2 en memoria por defecto; se pierde al reiniciar. MySQL configurable mediante DB_URL, DB_USER, DB_PASSWORD. No publicar claves. No se ha probado MySQL en esta evidencia.

## Convenciones
JSON, fechas AAAA-MM-DD, costos en COP, kilómetros y minutos. Los recursos privados requieren `Authorization: Bearer <accessToken>`. No se exponen hashes. El cierre de sesión corresponde al cliente (eliminar token); no hay revocación anticipada. Los recordatorios son registros consultables, no notificaciones automáticas. Los viajes guardan rutas descritas por origen y destino, no calculan navegación GPS. Los proveedores son contactos del usuario.

## Servicios existentes
| Método | Ruta | Respuesta correcta | Función |
|---|---|---|---|
| GET | /api/health | 200 | Estado del servidor |
| POST | /api/auth/register | 201 | Crear cuenta y token |
| POST | /api/auth/login | 200 | Validar credenciales y emitir token |
| GET | /api/motorcycles | 200 | Listar motos propias |
| POST | /api/motorcycles | 201 | Registrar moto |
| GET | /api/motorcycles/{id} | 200 | Consultar moto |
| PUT | /api/motorcycles/{id} | 200 | Actualizar moto |
| DELETE | /api/motorcycles/{id} | 204 | Eliminar moto y registros asociados |
| GET | /api/motorcycles/{motorcycleId}/maintenance | 200 | Listar mantenimientos |
| POST | /api/motorcycles/{motorcycleId}/maintenance | 201 | Registrar mantenimiento |
| PUT | /api/motorcycles/{motorcycleId}/maintenance/{id} | 200 | Editar mantenimiento |
| DELETE | /api/motorcycles/{motorcycleId}/maintenance/{id} | 204 | Eliminar mantenimiento |
| GET | /api/profile | 200 | Consultar identidad sin contraseña |

Ejemplos de cuerpos:
- Registro: `{"fullName":"Motero Demo","email":"rider@example.test","password":"MotoDemo2026"}`. Login: los campos email y password. Ambos devuelven accessToken, tokenType y expiresInSeconds.
- Moto: `{"brand":"Yamaha","model":"FZ","modelYear":2022,"plate":"ABC123","odometerKm":12000}`. La respuesta incluye id y atributos de la moto.
- Mantenimiento: `{"category":"Aceite","description":"Cambio preventivo","serviceDate":"2026-12-05","odometerKm":12000,"cost":85000}`. La respuesta incluye id y datos del registro.
- Perfil: devuelve id, fullName, email.

## expenses
Base: `/api/motorcycles/{motorcycleId}/expenses`.

| Método | Ruta relativa | Resultado |
|---|---|---|
| GET | / | 200, lista |
| POST | / | 201, registro creado |
| GET | /{id} | 200, registro |
| PUT | /{id} | 200, registro actualizado |
| DELETE | /{id} | 204, sin cuerpo |

Cuerpo de POST y PUT:
```json
{
  "category": "Combustible",
  "description": "Tanqueada",
  "expenseDate": "2026-12-05",
  "amount": 45000
}
```
Respuesta de creación/consulta/edición: los mismos atributos más id (UUID). Campos obligatorios. category: @NotBlank @Size(max=60); description: @NotBlank @Size(max=250); expenseDate: @NotNull; amount: @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2). Los registros pertenecen a la motocicleta del usuario.

## trips
Base: `/api/motorcycles/{motorcycleId}/trips`.

| Método | Ruta relativa | Resultado |
|---|---|---|
| GET | / | 200, lista |
| POST | / | 201, registro creado |
| GET | /{id} | 200, registro |
| PUT | /{id} | 200, registro actualizado |
| DELETE | /{id} | 204, sin cuerpo |

Cuerpo de POST y PUT:
```json
{
  "origin": "Santa Rosa de Cabal",
  "destination": "Pereira",
  "tripDate": "2026-12-05",
  "distanceKm": 20,
  "durationMinutes": 40
}
```
Respuesta de creación/consulta/edición: los mismos atributos más id (UUID). Campos obligatorios. origin: @NotBlank @Size(max=120); destination: @NotBlank @Size(max=120); tripDate: @NotNull; distanceKm: @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2); durationMinutes: @NotNull @Min(1). Los registros pertenecen a la motocicleta del usuario.

## reminders
Base: `/api/motorcycles/{motorcycleId}/reminders`.

| Método | Ruta relativa | Resultado |
|---|---|---|
| GET | / | 200, lista |
| POST | / | 201, registro creado |
| GET | /{id} | 200, registro |
| PUT | /{id} | 200, registro actualizado |
| DELETE | /{id} | 204, sin cuerpo |

Cuerpo de POST y PUT:
```json
{
  "title": "Cambio de aceite",
  "dueDate": "2027-01-05",
  "dueOdometerKm": 15000,
  "completed": false
}
```
Respuesta de creación/consulta/edición: los mismos atributos más id (UUID). Campos obligatorios. title: @NotBlank @Size(max=120); dueDate: @NotNull; dueOdometerKm: @NotNull @Min(0) @Max(2000000); completed: @NotNull. Los registros pertenecen a la motocicleta del usuario.

## providers
Base: `/api/providers`.

| Método | Ruta relativa | Resultado |
|---|---|---|
| GET | / | 200, lista |
| POST | / | 201, registro creado |
| GET | /{id} | 200, registro |
| PUT | /{id} | 200, registro actualizado |
| DELETE | /{id} | 204, sin cuerpo |

Cuerpo de POST y PUT:
```json
{
  "name": "Taller de prueba",
  "service": "Mantenimiento",
  "phone": "3000000000",
  "address": "Dirección de ejemplo"
}
```
Respuesta de creación/consulta/edición: los mismos atributos más id (UUID). Campos obligatorios. name: @NotBlank @Size(max=120); service: @NotBlank @Size(max=120); phone: @NotBlank @Size(max=30); address: @NotBlank @Size(max=250). Los registros pertenecen al usuario autenticado.

## Errores y alcance
400: datos inválidos; 401: token ausente o inválido o credenciales incorrectas; 404: recurso inexistente o ajeno; 409: correo o placa duplicados. En el backend se valida la pertenencia de los registros. Pruebas automatizadas con MockMvc y H2 mediante `mvn verify`. La siguiente evidencia AA5-EV04 documentará las pruebas en Postman. Esta versión cubre el backend; no implica que la interfaz React o Android ya esté conectada a todos los servicios.

## Versionamiento
Código base: AA2-EV01, ampliado sin modificar esa entrega ni AA5-EV01. Repositorio: https://github.com/danielatorovalencia341/MotoCore-SENA/tree/main/AA5-EV03
