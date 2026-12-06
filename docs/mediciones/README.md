# Mediciones de los requisitos de calidad

## RQ-01 · Disponibilidad (SCRUM-46)

**Meta:** con plazos-service caído, los reportes se registran en menos de 2 s; cuando plazos-service vuelve, todos obtienen su plazo en 60 s o menos.

**Cómo se mide:**

1. Levantar todo: `docker compose up --build` y esperar a que arranque.
2. En otra terminal, desde la raíz del repositorio:

   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\medir-rq01.ps1
   ```

3. El script primero hace una consulta de calentamiento (la primera petición autenticada después de arrancar tarda varios segundos porque descarga las llaves de Keycloak y abre la conexión a la base de datos; en una primera corrida sin calentamiento el reporte #1 tardó 9,1 s y los demás menos de 80 ms). Después detiene plazos-service, registra 10 reportes como `solicitante1` midiendo cada respuesta, vuelve a levantar plazos-service y consulta los reportes hasta que todos tienen plazo.
4. La tabla queda en [`rq01-resultados.md`](rq01-resultados.md): número de cada reporte, tiempo de respuesta, hora en que obtuvo su plazo y segundos desde que plazos-service volvió.

Los reportes se registran con las mismas llamadas HTTP que usa el frontend (`POST /api/tiquetes` con el token de Keycloak).
