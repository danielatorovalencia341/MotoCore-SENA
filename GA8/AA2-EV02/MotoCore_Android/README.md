# MotoCore Android — GA8-AA2-EV02

Aplicación Android nativa en Java y XML. Alcance verificado el 7 de diciembre de 2026: registro e inicio de sesión, alta y consulta de motocicletas, registro y consulta de mantenimientos, persistencia entre sesiones.

## Compilar y probar
Requisitos: SDK 36 y JDK compatible con Gradle 8.14.8 (por ejemplo JVM 21).
En Android Studio abrir esta carpeta. En Windows:
` .\gradlew.bat :app:testDebugUnitTest `
` .\gradlew.bat :app:assembleDebug `
El informe de pruebas se genera en app/build/reports/tests/testDebugUnitTest/index.html.
La URL de Render está en gradle.properties. No se publican credenciales ni capturas con datos de usuario.
Resultados observados en el equipo de la aprendiz: 12 pruebas del cliente API, 0 fallos, 0 ignoradas, duración 0.336 s; Gradle 8.14.8. El reporte original forma parte de la entrega académica.
Los módulos de gastos, recorridos, recordatorios y otras funciones no están incorporados aún a esta versión móvil; las pruebas automatizadas de interfaz tampoco se han ejecutado. La mejora de contraste de formularios está aplazada.
