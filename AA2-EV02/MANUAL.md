# MotoCore — módulo web
Requisitos: Java 17, Maven y Tomcat 10.1.
Ejecutar mvn clean package dentro de motocore-web. Copiar target/motocore-web-1.0.0.war a webapps de Tomcat e iniciar el servidor.
Abrir http://localhost:8080/motocore-web-1.0.0/motorcycles.
GET lista las motocicletas; POST registra, actualiza y elimina mediante formularios JSP. H2 almacena los registros en el directorio personal del usuario del servidor.
Pruebas manuales pendientes: registrar una placa ABC123, editar modelo, consultar, eliminar, intentar placa duplicada y datos inválidos. Este módulo académico local no incluye autenticación.
