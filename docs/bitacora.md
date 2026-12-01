# Bitácora de decisiones

| Fecha | Decisión | Alternativas descartadas | Por qué se descartaron | Requisito de calidad |
|-------|----------|--------------------------|------------------------|----------------------|
| 2026-10-19 | Un solo repositorio (monorepo) con `frontend/`, `tiquetes-service/` y `plazos-service/` | Un repositorio por componente | Con varios repos el `compose.yaml` y el CI deben coordinar versiones entre repos; el enunciado pide un solo comando para levantar todo | RQ-02 Testabilidad (un solo pipeline de CI) |
| 2026-10-19 | `tiquetes-service` no declara `depends_on` hacia `plazos-service` en Docker Compose | Hacer que tiquetes espere a que plazos esté sano | Si tiquetes depende de plazos para arrancar, una caída de plazos impide registrar reportes | RQ-01 Disponibilidad |
| 2026-10-19 | Timeout HTTP de 1 s (conexión) y 1 s (lectura) hacia plazos-service, declarado en configuración | Usar el timeout por defecto del sistema operativo | Sin timeout la respuesta tarda lo que tarde el SO en rendirse y no se cumple el límite de 2 s | RQ-01 Disponibilidad |
| 2026-10-19 | plazos-service devuelve horas del compromiso; tiquetes calcula la fecha de vencimiento | plazos-service devuelve la fecha ya calculada | Si plazos calculara la fecha, al reintentar más tarde la fecha quedaría corrida respecto a la creación real | RQ-01 Disponibilidad |
| 2026-10-19 | Compilación de los servicios dentro de Docker (build multi-etapa con Maven) | Exigir Maven y JDK instalados en cada máquina | El enunciado pide levantar el sistema desde cero en una máquina limpia | Restricción: un solo comando |
| 2026-10-19 | RabbitMQ como corredor de mensajes | Kafka | Kafka exige más infraestructura (KRaft/ZooKeeper) y su fortaleza (alto volumen, reprocesar historial) no la pide ningún requisito | RQ-01 Disponibilidad (menos piezas que pueden fallar) |
