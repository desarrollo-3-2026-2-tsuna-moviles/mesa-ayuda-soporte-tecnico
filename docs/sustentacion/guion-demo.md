# Guion de sustentación y demo de disponibilidad

Equipo **Error de Capa 8** · Desarrollo de Software III · Universidad del Valle  
Integrantes: Laura Sofía Rivera Arias · Sebastián Barco Espitia · Joan Esteban Villamil Largo · Santiago Montoya Mayor  
Atributo asignado: **Disponibilidad (RQ-01)**

---

## 1. Contexto y arquitectura (2 min)

- **Problema**: los reportes de soporte llegan sin canal único ni plazo explícito; si el servicio que calcula plazos falla, el usuario no puede dejar de reportar fallas.
- **Arquitectura**:
  - `frontend` (Angular 22 standalone + Signals en `TiquetesStore`, puerto `4200`)
  - `tiquetes-service` (Spring Boot + PostgreSQL propio, puerto `8081`) — el servicio esencial que nunca deja de recibir reportes
  - `plazos-service` (Spring Boot + PostgreSQL propio, puerto `8082`) — tabla de compromisos, consumidor RabbitMQ y tablero de vencimientos
  - `keycloak` (reino `mesa-ayuda` exportado en JSON, puerto `8080`, roles `solicitante` y `agente`)
  - `minio` (almacenamiento S3 de capturas, hasta 3 imágenes de 5 MB, consola `9001`)
  - `rabbitmq` (exchange `tiquetes.eventos`, routing key `tiquete.cambio-estado`, consola `15672`)

---

## 2. Recorrido por los 4 ejes del curso (3 min)

1. **Eje 1 · Servicios REST**: `tiquetes-service` y `plazos-service` por capas, validación Bean Validation, paginación de 20 elementos ordenada por vencimiento (`RF-04`) y `GlobalExceptionHandler`.
2. **Eje 2 · Cliente Angular**: componentes standalone sin `NgModule` ni `NgRx`; estado compartido en [`TiquetesStore`](../../frontend/src/app/core/state/tiquetes.store.ts) con `signal()` y `computed()`; vistas separadas para `solicitante` (`/solicitante/mis-reportes`, detalle con cierre y reapertura `RF-10`) y `agente` (`/agente/bandeja`, `/agente/tablero`, `/agente/compromisos`, `/agente/resumen`).
3. **Eje 3 · Seguridad y archivos**: login OIDC con Keycloak, guardas e interceptor JWT, matriz de autorización en `SecurityConfig` + regla de dueño en servicios, y capturas en MinIO (`RF-02`) guardando solo `claveObjeto` en PostgreSQL.
4. **Eje 4 · Comunicación asíncrona**: al cambiar de estado (`RF-06`) `tiquetes-service` publica `TiqueteCambioDeEstado` en RabbitMQ y `plazos-service` (`ConsumidorTiquetes`) actualiza su tablero sin intervención manual (`RF-07`).

---

## 3. Demo en vivo de RQ-01 · Disponibilidad (3 min)

1. Con todo el sistema arriba (`docker compose up --build`), abrir http://localhost:4200 e iniciar sesión como `solicitante1` / `solicitante1`.
2. Detener `plazos-service` en vivo:
   ```bash
   docker compose stop plazos-service
   ```
3. Desde la vista **Mis reportes**, registrar un nuevo reporte (por ejemplo, `"Sin acceso a impresora"` · `HARDWARE` · `ALTA`).
4. **Mostrar**:
   - El reporte se guarda inmediatamente (< 2 s gracias al timeout total de 1,5 s configurado en `application.yml`).
   - La interfaz devuelve su número y muestra explícitamente el estado **`Plazo pendiente de calcular`**.
5. Volver a levantar `plazos-service`:
   ```bash
   docker compose start plazos-service
   ```
6. Esperar ~10–15 s (el `ReintentoPlazosJob` corre cada 10 s), hacer clic en **Actualizar** en Angular y **mostrar** que el vencimiento pasó de `PENDIENTE` a `CALCULADO` sin intervención manual.
7. Mostrar la tabla medida formalmente en [`docs/mediciones/rq01-resultados.md`](../mediciones/rq01-resultados.md) (10/10 reportes registrados en máx. 1868 ms; recuperación completa en 9.1 s).

---

## 4. Demo de RF-06 + RF-07 (Evento asíncrono y tablero) (1 min)

1. Iniciar sesión como `agente1` / `agente1`.
2. Abrir **Tablero** (`/agente/tablero`) y ubicar un reporte activo.
3. En **Bandeja** (`/agente/bandeja`), pasarlo a `RESUELTO`.
4. Volver a **Tablero** y presionar **Actualizar**: el reporte desaparece automáticamente en menos de 5 s gracias al evento `TiqueteCambioDeEstado` consumido por `plazos-service`.

---

## 5. Evidencias de RQ-02 y RQ-03 (1 min)

- **RQ-02 (Testabilidad)**: cobertura de dominio **97.19 %** (`tiquetes-service`) y **97.46 %** (`plazos-service`), ejecución en < 60 s sin contenedores, e inyección de error deliberado documentada en [`docs/mediciones/rq02-resultados.md`](../mediciones/rq02-resultados.md).
- **RQ-03 (Seguridad)**: guion reproducible de 16 peticiones + 401 (`bash docs/mediciones/rq03-seguridad.sh`) y consulta de auditoría `GET /api/auditoria/rechazos` documentada en [`docs/mediciones/rq03-resultados.md`](../mediciones/rq03-resultados.md).

---

## 6. Defensa de decisiones clave (`docs/bitacora.md`)

- **¿Por qué `tiquetes-service` no depende de `plazos-service` en `compose.yaml`?** Para que una caída de `plazos-service` nunca impida arrancar ni registrar reportes (`RQ-01`).
- **¿Por qué `plazos-service` devuelve horas y no la fecha ya sumada?** Para que al reintentar un plazo `PENDIENTE` minutos después, el vencimiento se calcule desde `fechaCreacion` real (`RQ-01`).
- **¿Por qué `GET /api/compromisos` no exige token?** Porque `ReintentoPlazosJob` corre en segundo plano sin sesión de usuario detrás (`RQ-01`).
- **¿Por qué `jwk-set-uri` en vez de `issuer-uri`?** Porque dentro de Docker Keycloak responde en `keycloak:8080` mientras el navegador obtiene tokens con emisor `localhost:8080` (`Seguridad`).
- **¿Por qué `AlmacenCapturas` detrás de interfaz?** Para probar `tiquetes-service` en CI y local con `AlmacenEnMemoria` sin depender de MinIO (`RQ-02`).
