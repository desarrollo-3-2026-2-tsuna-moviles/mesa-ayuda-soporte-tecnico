# Frontend · Mesa de ayuda

Angular (componentes standalone, sin NgModule ni NgRx).

## Correr en local

```bash
cd frontend
npm install
npm start
```

Abre http://localhost:4200

## Rutas

| Ruta | Vista |
|------|-------|
| `/` | Inicio |
| `/solicitante/mis-reportes` | Solicitante: sus reportes |
| `/agente/bandeja` | Agente: bandeja de reportes |
| `/agente/tablero` | Agente: tablero de vencimientos |
| `/solicitante/reportes/:numero` | Solicitante: detalle de un reporte propio |
| `/agente/reportes/:numero` | Agente: expediente del reporte (historial, capturas y comentarios) |

Las rutas `/solicitante/...` y `/agente/...` están protegidas por rol (`rolGuard`).

## Inicio de sesión (SCRUM-40)

Necesita Keycloak corriendo (`docker compose up keycloak`). Usuarios de prueba:

| Usuario | Contraseña | Rol |
|---------|------------|-----|
| solicitante1 | solicitante1 | solicitante |
| agente1 | agente1 | agente |

- `src/app/core/auth/auth.service.ts`: login, logout, usuario, roles y token.
- `src/app/core/auth/auth.guard.ts`: deja entrar a cada vista solo con el rol correcto.
- `src/app/core/auth/token.interceptor.ts`: agrega `Authorization: Bearer <token>` a las llamadas a tiquetes-service y plazos-service.

## Pruebas

```bash
npm test -- --watch=false
```
