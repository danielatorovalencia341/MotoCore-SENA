# MotoCore — GA8-220501096-AA1-EV02 | Módulos integrados

Esta entrega utiliza la versión integrada verificada en AA1-EV01, commit c2e5e3beb9076134066e2e58753138bda76917f2. No se duplica el código fuente.

- [Código fuente fijado a la versión](https://github.com/danielatorovalencia341/MotoCore-SENA/tree/c2e5e3beb9076134066e2e58753138bda76917f2/GA8/AA1-EV01)
- [Verificación CI](https://github.com/danielatorovalencia341/MotoCore-SENA/actions/runs/47589472702)
- [Compilados y resultados CI](https://github.com/danielatorovalencia341/MotoCore-SENA/actions/runs/47589472702/artifacts/15961619398) (requiere sesión y caduca).
- El ZIP de entrega conserva el JAR, la distribución React, el código, los resultados y el manual.

## Despliegue local
Extraer el ZIP y ejecutar INICIAR_MOTOCORE_WEB.bat con Java 17. Mantener abierta la consola y abrir http://localhost:8081. Salud: http://localhost:8081/api/health. La interfaz y la API comparten origen. H2 en memoria: los datos se pierden al detener el proceso. El lanzador genera una clave JWT temporal. No abrir index.html directamente desde el explorador.

## Pruebas
CI: 10 pruebas unitarias de frontend, 5 métodos de prueba backend y una prueba integral de navegador aprobados; capturas auténticas en el paquete. Verificación adicional del JAR: 39 solicitudes HTTP correctas, incluyendo la página principal y los servicios. Consultar pruebas/verificacion_ejecutable.json en el ZIP de entrega.

## Alcance
No existe URL pública operativa confirmada. No se dispone de acta de aprobación firmada; la matriz de requerimientos documenta trazabilidad técnica y queda pendiente de aprobación formal. MySQL es configurable, no verificado; no se implementa navegación GPS ni notificaciones automáticas. El entorno es académico local.
