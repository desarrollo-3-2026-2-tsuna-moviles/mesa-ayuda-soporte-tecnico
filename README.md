# Mesa de ayuda de soporte técnico

Proyecto de **Desarrollo de Software III** · Universidad del Valle
Equipo **Error de Capa 8**: Laura Sofía Rivera Arias · Sebastián Barco Espitia · Joan Esteban Villamil Largo · Santiago Montoya Mayor
Atributo de calidad asignado: **Disponibilidad**

El sistema recibe reportes de falla, los clasifica, los asigna y vigila que cada uno se responda dentro del plazo de su categoría. Los reportes se pueden registrar **aunque el servicio de plazos esté caído**.

## Estructura

```
mesa-ayuda/
├── tiquetes-service/     Spring Boot · reportes, asignación, estados, historial   (puerto 8081)
├── plazos-service/       Spring Boot · tabla de compromisos y tablero             (puerto 8082)
├── frontend/             Angular · vistas de solicitante y agente                (puerto 4200)
├── keycloak/             Reino exportado (roles, cliente y usuarios de prueba)
├── docs/
│   ├── contrato-plazos.md   Contrato HTTP y del evento entre los dos servicios
│   └── bitacora.md          Bitácora de decisiones
├── .github/workflows/    Integración continua
└── compose.yaml          Levanta todo con un solo comando
```

## Requisitos

Solo **Docker Desktop**. No hace falta tener Java ni Maven instalados: los servicios se compilan dentro de Docker.

## Levantar el sistema desde cero

```bash
git clone <url-del-repo>
cd mesa-ayuda
docker compose up --build
```

La primera vez tarda varios minutos porque descarga imágenes y dependencias de Maven.

| Componente | URL | Credenciales |
|------------|-----|--------------|
| tiquetes-service | http://localhost:8081 | — |
| plazos-service | http://localhost:8082 | — |
| Keycloak | http://localhost:8080 | admin / admin |
| Consola MinIO | http://localhost:9001 | minio / minio12345 |
| Consola RabbitMQ | http://localhost:15672 | guest / guest |

### Usuarios de prueba (reino `mesa-ayuda`)

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| solicitante1 | solicitante1 | solicitante |
| solicitante2 | solicitante2 | solicitante |
| agente1 | agente1 | agente |
| agente2 | agente2 | agente |

## Comprobar que los servicios se hablan

```bash
# plazos-service directo
curl "http://localhost:8082/api/compromisos?categoria=RED&prioridad=ALTA"

# tiquetes-service llamando a plazos-service
curl "http://localhost:8081/api/diagnostico/plazos?categoria=RED&prioridad=ALTA"
```

Línea base de RQ-01 (plazos-service caído):

```bash
docker compose stop plazos-service
curl -w "\nTiempo: %{time_total} s\n" "http://localhost:8081/api/diagnostico/plazos?categoria=RED&prioridad=ALTA"
docker compose start plazos-service
```

> En PowerShell use `curl.exe` en lugar de `curl`.

## Ejecutar las pruebas

Con Maven instalado:

```bash
cd tiquetes-service
mvn verify
```

Las pruebas usan una base de datos en memoria (H2), así que no necesitan Docker.

## Flujo de trabajo con Git

- `main`: solo lo que pasó el CI y se revisó.
- `develop`: integración del equipo.
- Ramas por tarea: `feature/rf-01-registrar-reporte`, `fix/...`
- Todo entra a `develop` por pull request y con el CI en verde.
