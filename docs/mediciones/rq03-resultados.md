# RQ-03 · Medición de seguridad (matriz de 16 peticiones, 403/401 y auditoría)

Guion reproducible contra el sistema levantado (`docker compose up --build`): [`rq03-seguridad.sh`](rq03-seguridad.sh)

```bash
bash docs/mediciones/rq03-seguridad.sh
```

## 1. Matriz de autorización (16 peticiones + 401 sin token)

Todas las reglas están implementadas en los servicios Spring Boot (`SecurityConfig`, validación de dueño en `TiqueteService` / `CambioEstadoService` / `CapturaService` / `ComentarioService` / `ReaperturaService`) y verificadas automáticamente en `MatrizAutorizacionTest`, `ComentarioSeguridadTest`, `ReaperturaSeguridadTest` (`tiquetes-service`) y `SeguridadTest` (`plazos-service`).

| # | Operación | Rol | Endpoint | Esperado | Verificación automática | Auditoría (`401`/`403`) |
|---|---|---|---|---|---|---|
| 1 | Registrar un reporte | `solicitante` | `POST /api/tiquetes` | `201` | `201 Created` (`MatrizAutorizacionTest`) | — |
| 2 | Registrar un reporte | `agente` | `POST /api/tiquetes` | `201` | `201 Created` (`MatrizAutorizacionTest`) | — |
| 3 | Ver un reporte propio | `solicitante` | `GET /api/tiquetes/{n}` | `200` | `200 OK` (`MatrizAutorizacionTest`) | — |
| 4 | Ver un reporte propio | `agente` | `GET /api/tiquetes/{n}` | `200` | `200 OK` (`MatrizAutorizacionTest`) | — |
| 5 | Ver un reporte ajeno | `solicitante` | `GET /api/tiquetes/{ajeno}` | `403` (sin filtrar datos) | `403 Forbidden` + sin datos del recurso (`MatrizAutorizacionTest`) | Registrado en `intentos_rechazados` |
| 6 | Ver un reporte ajeno | `agente` | `GET /api/tiquetes/{ajeno}` | `200` | `200 OK` (`MatrizAutorizacionTest`) | — |
| 7 | Asignar o reasignar | `solicitante` | `PUT /api/tiquetes/{n}/asignacion` | `403` | `403 Forbidden` (`MatrizAutorizacionTest`) | Registrado en `intentos_rechazados` |
| 8 | Asignar o reasignar | `agente` | `PUT /api/tiquetes/{n}/asignacion` | `200` | `200 OK` (`MatrizAutorizacionTest`) | — |
| 9 | Cambiar el estado | `solicitante` | `PUT /api/tiquetes/{n}/estado` | `403` (si no es cierre propio) | `403 Forbidden` (`MatrizAutorizacionTest`) | Registrado en `intentos_rechazados` |
| 10 | Cambiar el estado | `agente` | `PUT /api/tiquetes/{n}/estado` | `200` | `200 OK` (`MatrizAutorizacionTest`) | — |
| 11 | Cerrar un reporte | `solicitante` | `PUT /api/tiquetes/{propio}/estado` (`RESUELTO` → `CERRADO`) | `200` (`403` si es ajeno) | `200 OK` propio / `403` ajeno (`MatrizAutorizacionTest`) | `403` ajeno registrado |
| 12 | Cerrar un reporte | `agente` | `PUT /api/tiquetes/{n}/estado` (`RESUELTO` → `CERRADO`) | `200` | `200 OK` (`CambioEstadoService` + `MatrizAutorizacionTest`) | — |
| 13 | Editar tabla de compromisos | `solicitante` | `PUT /api/compromisos/{id}` | `403` | `403 Forbidden` (`SeguridadTest`) | Registrado en `intentos_rechazados` |
| 14 | Editar tabla de compromisos | `agente` | `PUT /api/compromisos/{id}` | `200` | `200 OK` (`CompromisoAdminControllerTest` / `SeguridadTest`) | — |
| 15 | Ver tablero de vencimientos | `solicitante` | `GET /api/tablero` | `403` | `403 Forbidden` (`SeguridadTest`) | Registrado en `intentos_rechazados` |
| 16 | Ver tablero de vencimientos | `agente` | `GET /api/tablero` | `200` | `200 OK` (`SeguridadTest`) | — |
| 17 | Petición sin token | `anónimo` | `GET /api/tiquetes` / `/api/tablero` | `401` | `401 Unauthorized` (`SeguridadTest` + `MatrizAutorizacionTest`) | Registrado en `intentos_rechazados` |

## 2. Verificación de confidencialidad y detección

- **Confidencialidad (0 filtración)**: el manejador global (`GlobalExceptionHandler` + `RechazoSinPermiso`) responde `403 Forbidden` con el mensaje genérico `"No tienes permiso para acceder a este recurso"`, sin incluir número, título ni descripción del reporte ajeno.
- **Detección (auditoría)**: cada `401` y `403` en ambos servicios queda persistido en la tabla `intentos_rechazados` (fecha/hora, usuario, método y ruta) y es consultable por el agente en `GET /api/auditoria/rechazos` (`RegistroRechazosTest`, `MatrizAutorizacionTest`, `SeguridadTest`).
