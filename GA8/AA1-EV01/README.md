# MotoCore — GA8-220501096-AA1-EV01

Integración web React con la API de GA7-AA5-EV03/04. UI adaptada al diseño oscuro de MotoCore y formularios reutilizables. El token JWT vive en memoria, no se guarda en localStorage. El JAR integrado sirve los estáticos y las rutas REST en el mismo origen. Ejecutar con Java 17, PORT=8081 y JWT_SECRET (32 bytes aleatorios en Base64). Base H2 en memoria; no se afirma despliegue público ni MySQL probado. 

Desarrollo: frontend npm install, npm run dev; backend mvn -B verify. Compilación: npm run build y copiar dist a backend/src/main/resources/static antes de mvn package. Pruebas: npm test, mvn verify y Playwright con servidor activo en 8081. 
