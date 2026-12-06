# RQ-01 · Medición de disponibilidad

Fecha: 2026-12-06 16:40  ·  Usuario: solicitante1  ·  Reportes: 10

Procedimiento: con el sistema arriba se hizo una consulta de calentamiento (909 ms; la primera petición autenticada descarga las llaves de Keycloak y abre la conexión a la base de datos). Luego se detuvo plazos-service, se registraron 10 reportes midiendo el tiempo de respuesta, se levantó plazos-service y se consultó cada reporte hasta que obtuvo su plazo (cola de reintento cada 10 s).

| # | Número de reporte | Tiempo de respuesta (ms) | Plazo al registrar | Hora en que obtuvo el plazo | Segundos desde que plazos-service volvió |
|---|---|---|---|---|---|
| 1 | 21 | 1868 | PENDIENTE | 16:40:42 | 7.7 |
| 2 | 22 | 1556 | PENDIENTE | 16:40:42 | 7.7 |
| 3 | 23 | 1527 | PENDIENTE | 16:40:42 | 7.7 |
| 4 | 24 | 1548 | PENDIENTE | 16:40:42 | 7.8 |
| 5 | 25 | 1337 | PENDIENTE | 16:40:42 | 7.8 |
| 6 | 26 | 51 | PENDIENTE | 16:40:42 | 7.8 |
| 7 | 27 | 44 | PENDIENTE | 16:40:42 | 7.9 |
| 8 | 28 | 21 | PENDIENTE | 16:40:42 | 7.9 |
| 9 | 29 | 59 | PENDIENTE | 16:40:43 | 9 |
| 10 | 30 | 73 | PENDIENTE | 16:40:44 | 9.1 |

## Resumen

| Criterio | Meta | Resultado | ¿Cumple? |
|---|---|---|---|
| Registro con plazos-service caído | 10 de 10 en menos de 2 s | 10 de 10 · máximo 1868 ms · promedio 808 ms | Sí |
| Plazo completado tras recuperarse | Todos en 60 s o menos | 10 de 10 · el último a los 9.1 s | Sí |

plazos-service volvió a responder a las 16:40:34, 12.3 s después de ejecutar `docker compose start`. Los segundos de la tabla se cuentan desde ese momento.
