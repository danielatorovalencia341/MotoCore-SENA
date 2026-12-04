# Plan de pruebas — GA7-220501096-AA3-EV02
Proyecto MotoCore — Daniela Toro Valencia

Base: módulo AA3-EV01. RF-05 consulta y RF-06 registro. Edición y eliminación son operaciones complementarias del módulo.

| Caso | Entrada o acción | Resultado esperado |
|---|---|---|
| CP01 | Abrir /motorcycles | Listado y formulario visibles |
| CP02 | Yamaha, FZ, ABC123, 100 | Registro visible en listado |
| CP03 | Editar kilometraje a 200 | Registro actualizado |
| CP04 | Registrar otra moto con ABC123 | Mensaje de placa duplicada |
| CP05 | Kilometraje -1 | Rechazo |
| CP06 | Eliminar registro | Registro ausente |
| CP07 | Marca vacía | Rechazo |
| CP08 | Placa A@! | Rechazo |
| CP09 | Marca de 81 caracteres | Rechazo |
| CP10 | Kilometraje no numérico | Rechazo |
| CP11 | Kilometraje 0 | Registro aceptado |

CP01–CP06 cuentan con prueba automatizada previa aprobada: https://github.com/danielatorovalencia341/MotoCore-SENA/actions/runs/47441319468.
CP07–CP11 pendientes de ejecución. Las capturas y el video deben obtenerse de la aplicación ejecutada, no de prototipos.
