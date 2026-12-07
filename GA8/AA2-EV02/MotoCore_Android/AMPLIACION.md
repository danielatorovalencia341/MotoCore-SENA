# MotoCore Android — ampliación 1.1 (candidata)

Rama de desarrollo independiente de la versión 1.0 aprobada en el emulador.
Se incorporan consultas y CRUD para motos, mantenimientos, gastos (incluye combustible como categoría), recorridos, recordatorios y proveedores, además del perfil de solo lectura. Las rutas y campos provienen de los controladores Spring Boot de GA8/AA1-EV01/backend. No se implementan GPS, navegación de mapas, checklist, notificaciones programadas ni dashboard analítico; no se afirma que estén disponibles.
No se ha validado todavía la compilación o ejecución de esta ampliación. No sustituir el APK 1.0 de la entrega hasta tener pruebas de esta versión.

Pruebas JVM: gradlew :app:testDebugUnitTest
Pruebas de interfaz: gradlew :app:connectedDebugAndroidTest -PmotocoreApiBaseUrl=http://127.0.0.1:18888/api
La prueba de interfaz usa exclusivamente MockWebServer en el emulador; no se crean cuentas ni registros en Render. El APK normal conserva la URL HTTPS de Render. 
