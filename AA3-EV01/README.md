# MotoCore — GA7-220501096-AA3-EV01
**Aprendiz:** Daniela Toro Valencia

## Alcance
Módulo web Mis motos, adaptación del prototipo MotoCore. Permite registrar, consultar, editar y eliminar motocicletas con marca, modelo, placa y kilometraje. Implementa RF-05 y RF-06 en el alcance del módulo, conservando la placa del desarrollo anterior.

## Tecnologías
Java 17, Maven, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA y H2. La interfaz utiliza HTML y CSS responsive con fondo oscuro y acentos verdes.

## Ejecución
Desde la carpeta motocore-spring, ejecutar:
```sh
mvn clean verify
mvn spring-boot:run
```
Abrir http://localhost:8080/motorcycles. Los datos se almacenan localmente en H2.

## Verificación
La compilación y la prueba de integración CRUD, edición, placa duplicada y kilometraje negativo finalizaron correctamente en GitHub Actions:
https://github.com/danielatorovalencia341/MotoCore-SENA/actions/runs/47441319468

## Versionamiento
https://github.com/danielatorovalencia341/MotoCore-SENA/tree/main/AA3-EV01

Este proyecto corresponde al módulo web, no a la totalidad de la aplicación móvil.
