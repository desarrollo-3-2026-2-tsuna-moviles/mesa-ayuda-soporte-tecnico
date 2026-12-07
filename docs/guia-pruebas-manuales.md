# Guía de pruebas manuales (Walkthrough completo del equipo)

Guía paso a paso para que el equipo valide de punta a punta todos los requisitos funcionales (**RF-01..RF-11**) y de calidad (**RQ-01..RQ-03**) siguiendo el flujo real de usuario.

---

## Paso 0 · Arranque del sistema

1. En local (con Docker Desktop / Docker Engine activo):
   ```bash
   docker compose down -v
   docker compose up --build
   ```
2. En despliegue híbrido (`TB-7304X-platform`): abrir `https://mesa-ayuda.tsuna2001.win`.
3. Verificar disponibilidad de componentes:
   - **Frontend (Angular)**: `http://localhost:4200` (o `https://mesa-ayuda.tsuna2001.win`)
   - **Keycloak**: `http://localhost:8080` (`admin` / `admin`)
   - **MinIO**: `http://localhost:9001` (`minio` / `minio12345`)
   - **RabbitMQ**: `http://localhost:15672` (`guest` / `guest`)
   - **tiquetes-service**: `http://localhost:8081/actuator/health`
   - **plazos-service**: `http://localhost:8082/actuator/health`

---

## Flujo A · Solicitante (`solicitante1` / `solicitante1`) — RF-01, RF-02, RF-03, RF-08

1. **Inicio de sesión**: entrar a la aplicación → clic en **Iniciar sesión** → ingresar como `solicitante1` / `solicitante1`.
   - *Esperado*: en el encabezado aparece `solicitante1 (solicitante)` y únicamente el menú **Solicitante → Mis reportes**.
2. **Guardas de ruta por rol**: intentar navegar manualmente a `/agente/bandeja` y `/agente/tablero`.
   - *Esperado*: redirige a `/sin-permiso`.
3. **Registrar reporte con capturas (RF-01, RF-02, RF-03)**: ir a **Mis reportes**.
   - Llenar **Título**: `"Impresora sin red"`, **Descripción**: `"No responde en piso 2"`, **Categoría**: `RED`, **Prioridad**: `ALTA`.
   - Adjuntar **1 a 3 imágenes** PNG/JPG (< 5 MB cada una). Clic en **Registrar reporte**.
   - *Esperado*: aparece el aviso verde con `Reporte #N registrado` y el **Plazo límite** calculado según la tabla de compromisos (`RED / ALTA`). El reporte aparece en la tabla inferior en estado `ABIERTO`.
   - *Pruebas negativas*: intentar seleccionar 4 archivos o una imagen > 5 MB → muestra validación sin perder el formulario.
4. **Detalle, descarga de capturas y comentarios inmutables (RF-02, RF-08)**: hacer clic en el título del reporte `#N`.
   - *Esperado*:
     - Se ven los 6+ campos del reporte; **Historial de movimientos** NO aparece para el solicitante.
     - En **Capturas**, clic en **Descargar** descarga el archivo desde MinIO.
     - En **Comentarios**, escribir un comentario y enviarlo → aparece con autor `solicitante1` y fecha/hora, sin botones de editar ni eliminar.
5. **Aislamiento entre solicitantes (RQ-03)**: cerrar sesión e ingresar como `solicitante2` / `solicitante2`.
   - En **Mis reportes**, el reporte `#N` de `solicitante1` NO debe aparecer.
   - Al navegar manualmente a `/solicitante/reportes/N`, muestra `"No tienes permiso para acceder a este recurso"` (`403` sin filtrar datos del reporte ajeno).

---

## Flujo B · Agente (`agente1` / `agente1`) — RF-04, RF-05, RF-06, RF-07, RF-08, RF-09, RF-11

1. **Inicio de sesión**: cerrar sesión e ingresar como `agente1` / `agente1`.
   - *Esperado*: menú muestra **Agente → Bandeja · Tablero · Compromisos · Resumen**.
2. **Bandeja paginada y filtros combinados (RF-04)**: abrir `/agente/bandeja`.
   - *Esperado*: muestra los 150+ reportes semilla paginados de **20 en 20**, ordenados por vencimiento.
   - Filtrar por **Estado** = `ABIERTO` y **Prioridad** = `ALTA` → clic en **Filtrar** → solo aparecen los que cumplen ambas condiciones. Clic en **Limpiar** para restablecer.
3. **Asignar y reasignar con historial (RF-05)**: ubicar el reporte `#N` del Flujo A.
   - Seleccionar `agente1` → **Asignar** → pasa a `ASIGNADO` con responsable `agente1`.
   - Cambiar a `agente2` → **Asignar** → responsable pasa a `agente2`.
   - Abrir `/agente/reportes/N` → **Historial de movimientos** muestra ambas asignaciones en orden cronológico con actor, fecha y estado anterior.
   - Agregar un comentario como `agente1`.
4. **Tablero de vencimientos y evento asíncrono (RF-06, RF-07)**:
   - Abrir `/agente/tablero` → verificar las 3 columnas (**Vencidos**, **Vence hoy**, **Vence esta semana**), la hora del servidor y que `#N` aparece en una sola lista.
   - Volver a `/agente/bandeja`, pasar `#N` a **`EN_PROGRESO`** y luego a **`RESUELTO`**.
   - Volver a `/agente/tablero` (< 5 s) y clic en **Actualizar** → `#N` desaparece automáticamente del tablero (evento `TiqueteCambioDeEstado` en RabbitMQ).
5. **Administrar tabla de compromisos (RF-09 opcional)**: abrir `/agente/compromisos`.
   - Modificar las horas de `HARDWARE / BAJA` (ej. `48`) → **Guardar**.
   - Verificar que nuevos reportes `HARDWARE / BAJA` toman el nuevo plazo y los anteriores conservan su vencimiento original.
6. **Resumen por categoría (RF-11 opcional)**: abrir `/agente/resumen`.
   - *Esperado*: conteo por categoría, estado, vencidos activos y fila total coincidente con la bandeja paginada.

---

## Flujo C · Cierre y reapertura (RF-10 opcional)

1. Ingresar como `solicitante1` / `solicitante1` y abrir `/solicitante/reportes/N` (en estado `RESUELTO`).
2. Clic en **Cerrar reporte** → el estado cambia a `CERRADO`.
3. En el formulario de reapertura, escribir el motivo `"El problema volvió a presentarse"` → clic en **Reabrir reporte**.
   - *Esperado*: el estado vuelve a `ASIGNADO` (solo permitido dentro de los 3 días posteriores al cierre).
4. Ingresar como `agente1` → abrir `/agente/reportes/N` → verificar el movimiento de reapertura con su motivo en el historial y que `#N` reapareció en `/agente/tablero`.

---

## Flujo D · Verificación de requisitos de calidad (RQ-01 y RQ-03)

1. **RQ-01 (Disponibilidad en vivo)**:
   - Logueado como `solicitante1`, detener `plazos-service`:
     ```bash
     docker compose stop plazos-service
     ```
   - Registrar un reporte en `/solicitante/mis-reportes`.
   - *Esperado*: responde en **< 2 s** con número `#M` y aviso amarillo **`Plazo pendiente de calcular`**.
   - Levantar `plazos-service`:
     ```bash
     docker compose start plazos-service
     ```
   - Esperar ~15 s y presionar **Actualizar** → el vencimiento se completa automáticamente (**< 60 s**).
2. **RQ-03 (Matriz de seguridad de 16 peticiones + auditoría)**:
   - Ejecutar `bash docs/mediciones/rq03-seguridad.sh` → verificar 16/16 peticiones + `401` y registros en `/api/auditoria/rechazos`.
