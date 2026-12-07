# Mediciones de los requisitos de calidad

Resumen de los tres escenarios de calidad medidos y reproducibles del proyecto:

| Requisito | Atributo | Meta | Resultado obtenido | Informe y evidencia |
|---|---|---|---|---|
| **RQ-01** | Disponibilidad | 100 % atendidos en modo degradado · detección ≤ 2 s · recuperación ≤ 60 s | 10/10 registrados · máx. 1868 ms (prom. 808 ms) · recuperación en 9.1 s | [`rq01-resultados.md`](rq01-resultados.md) · [`scripts/medir-rq01.ps1`](../../scripts/medir-rq01.ps1) |
| **RQ-02** | Testabilidad | Cobertura dominio ≥ 70 % · suite < 60 s · 0 contenedores · falla ante error inyectado | `tiquetes-service`: **97.19 %** (57 s) · `plazos-service`: **97.46 %** (44 s) · 7 pruebas fallan al inyectar error | [`rq02-resultados.md`](rq02-resultados.md) · [`rq02-cobertura/`](rq02-cobertura/) |
| **RQ-03** | Seguridad | 16 peticiones de la matriz cumplidas · 0 filtración de datos · 401 sin token · auditoría 401/403 | 16/16 + 401 verificados · mensaje genérico sin datos · registros en `intentos_rechazados` | [`rq03-resultados.md`](rq03-resultados.md) · [`rq03-seguridad.sh`](rq03-seguridad.sh) |

## Cómo reproducir cada medición

1. **RQ-01 (Disponibilidad)**:
   ```powershell
   docker compose up --build -d
   powershell -ExecutionPolicy Bypass -File scripts\medir-rq01.ps1
   ```
2. **RQ-02 (Testabilidad y cobertura)**:
   ```bash
   cd tiquetes-service && mvn -B verify
   cd ../plazos-service && mvn -B verify
   ```
3. **RQ-03 (Seguridad y auditoría)**:
   ```bash
   docker compose up --build -d
   bash docs/mediciones/rq03-seguridad.sh
   ```
