# Despliegue académico de MotoCore en Render

La configuración en render.yaml y el Dockerfile construyen React y Spring Boot en una sola imagen. El servicio escucha el puerto PORT proporcionado por Render. JWT_SECRET se genera automáticamente; nunca se incorpora al repositorio. El endpoint /api/health permite comprobar la disponibilidad.

En Render, conectar el repositorio MotoCore-SENA y crear un Blueprint con render.yaml. Seleccionar el plan Free. Tras el despliegue, verificar la URL asignada por Render, /api/health y el flujo de registro e inicio de sesión con datos ficticios.

No se debe utilizar información real o contraseñas personales en este entorno académico. H2 funciona en memoria; los datos se pierden al reiniciar el servidor. El plan gratuito puede suspender el servicio por inactividad. La URL pública todavía no ha sido verificada; no se afirma un despliegue exitoso hasta realizar esa comprobación.
