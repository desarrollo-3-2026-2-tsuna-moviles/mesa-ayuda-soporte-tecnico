# Mesa de ayuda de soporte técnico

Proyecto de **Desarrollo de Software III** · Universidad del Valle  
Equipo **Error de Capa 8**: Laura Sofía Rivera Arias · Sebastián Barco Espitia · Joan Esteban Villamil Largo · Santiago Montoya Mayor  
Atributo de calidad asignado: **Disponibilidad**

El sistema recibe reportes de falla, los clasifica, los asigna y vigila que cada uno se responda dentro del plazo de su categoría. Los reportes se pueden registrar **aunque el servicio de plazos esté caído**.

## Estructura

```text
mesa-ayuda/
├── tiquetes-service/     Spring Boot · reportes, asignación, estados, historial, capturas, comentarios (puerto 8081)
├── plazos-service/       Spring Boot · tabla de compromisos, consumidor RabbitMQ y tablero (puerto 8082)
├── frontend/             Angular standalone + Signals · vistas de solicitante y agente (puerto 4200)
├── keycloak/             Reino exportado (`mesa-ayuda-realm.json` con roles, cliente y usuarios de prueba)
├── docs/
│   ├── contrato-plazos.md   Contrato HTTP y del evento entre los dos servicios
│   ├── bitacora.md          Bitácora de decisiones de arquitectura
│   ├── mediciones/          Mediciones y guiones de RQ-01, RQ-02 (JaCoCo) y RQ-03
│   └── sustentacion/        Guion de sustentación y demo en vivo
├── scripts/
│   └── medir-rq01.ps1       Script de medición de disponibilidad (RQ-01)
├── .github/workflows/ci.yml Pipeline de integración continua (CI)
└── compose.yaml             Levanta todo el sistema con un solo comando
```

## Requisitos

Solo **Docker Desktop** (o Docker Engine + Docker Compose). No hace falta tener Java, Maven ni Node.js instalados: todos los servicios y el cliente Angular se compilan dentro de Docker.

## Levantar el sistema desde cero

```bash
git clone <url-del-repo>
cd mesa-ayuda-soporte-tecnico
docker compose up --build
```

La primera vez tarda varios minutos porque descarga imágenes base y dependencias de Maven/npm.

| Componente | URL | Credenciales |
|---|---|---|
| Cliente web Angular | http://localhost:4200 | Usuarios de prueba (abajo) |
| `tiquetes-service` | http://localhost:8081 | Token JWT de Keycloak |
| `plazos-service` | http://localhost:8082 | Token JWT de Keycloak |
| Keycloak | http://localhost:8080 | `admin` / `admin` |
| Consola MinIO | http://localhost:9001 | `minio` / `minio12345` |
| Consola RabbitMQ | http://localhost:15672 | `guest` / `guest` |

### Usuarios de prueba (reino `mesa-ayuda`)

| Usuario | Contraseña | Rol |
|---|---|---|
| `solicitante1` | `solicitante1` | `solicitante` |
| `solicitante2` | `solicitante2` | `solicitante` |
| `agente1` | `agente1` | `agente` |
| `agente2` | `agente2` | `agente` |

## Comprobar comunicación y disponibilidad (RQ-01)

```bash
# plazos-service directo
curl "http://localhost:8082/api/compromisos?categoria=RED&prioridad=ALTA"

# Medición completa de disponibilidad (RQ-01) con plazos-service caído:
powershell -ExecutionPolicy Bypass -File scripts\medir-rq01.ps1
```

## Ejecutar las pruebas y cobertura

Con Maven instalado (o mediante Docker `maven:3.9-eclipse-temurin-21`):

```bash
cd tiquetes-service && mvn -B verify
cd plazos-service && mvn -B verify
```

Las pruebas usan H2 en memoria y almacén de capturas en memoria, por lo que no necesitan Docker ni base de datos externa. JaCoCo verifica automáticamente que la cobertura de instrucciones en la capa de dominio sea **≥ 70 %**.

Para el cliente web Angular:

```bash
cd frontend
npm ci
npm run build
npm test -- --watch=false
```

## Entregables de calidad y documentación

- **Bitácora de decisiones**: [docs/bitacora.md](docs/bitacora.md)
- **Contrato entre servicios**: [docs/contrato-plazos.md](docs/contrato-plazos.md)
- **Mediciones de calidad**: [docs/mediciones/README.md](docs/mediciones/README.md)
  - RQ-01 Disponibilidad: [docs/mediciones/rq01-resultados.md](docs/mediciones/rq01-resultados.md)
  - RQ-02 Testabilidad (JaCoCo): [docs/mediciones/rq02-resultados.md](docs/mediciones/rq02-resultados.md)
  - RQ-03 Seguridad (16 peticiones + auditoría): [docs/mediciones/rq03-resultados.md](docs/mediciones/rq03-resultados.md)
- **Guion de sustentación y demo**: [docs/sustentacion/guion-demo.md](docs/sustentacion/guion-demo.md)

## Flujo de trabajo con Git

- `main`: código congelado y verificado por CI.
- `develop`: rama de integración del equipo.
- Ramas por tarea: `feature/SCRUM-XX-...`
- Todo entra por pull request con el CI en verde.
