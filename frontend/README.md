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

Las guardas por rol y el login con Keycloak se agregan en SCRUM-40.

## Pruebas

```bash
npm test -- --watch=false
```
