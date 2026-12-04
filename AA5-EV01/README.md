# MotoCore – servicio web de autenticación

GA7-220501096-AA5-EV01 | Daniela Toro Valencia

Java 17, Spring Boot y Maven. Ejecutar `mvn spring-boot:run` desde esta carpeta. Puerto 8080.

POST `/api/auth/registro` y POST `/api/auth/login`, con Content-Type application/json y cuerpo `{"usuario":"motero_demo","contrasena":"MotoDemo2026"}`.

Respuestas: 201 registro, 200 autenticación, 400 datos inválidos, 401 credenciales incorrectas, 409 usuario duplicado. Contraseñas protegidas con BCrypt. El almacenamiento es en memoria y se pierde al reiniciar; este caso académico no emite sesiones ni tokens.

Pruebas: `mvn test`.
