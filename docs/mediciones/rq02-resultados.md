# RQ-02 · Medición de testabilidad (cobertura y error inyectado)

Fecha: 2026-12-06  ·  Herramienta: JaCoCo 0.8.12 (`jacoco-maven-plugin`)  ·  Umbral exigido: ≥ 70 %

## 1. Cobertura de la capa de dominio y tiempo de ejecución

Los informes completos generados por `mvn -B verify` en GitHub Actions (sin contenedores ni base de datos externa) se encuentran adjuntos como archivos en [`rq02-cobertura/`](rq02-cobertura/):

- [`rq02-cobertura/tiquetes-service/index.html`](rq02-cobertura/tiquetes-service/index.html) ([`jacoco.csv`](rq02-cobertura/tiquetes-service/jacoco.csv) · [`jacoco.xml`](rq02-cobertura/tiquetes-service/jacoco.xml))
- [`rq02-cobertura/plazos-service/index.html`](rq02-cobertura/plazos-service/index.html) ([`jacoco.csv`](rq02-cobertura/plazos-service/jacoco.csv) · [`jacoco.xml`](rq02-cobertura/plazos-service/jacoco.xml))

| Servicio | Paquete evaluado | Instrucciones cubiertas | Instrucciones totales | Cobertura | Tiempo total CI (`mvn verify`) | Contenedores requeridos | ¿Cumple? |
|---|---|---:|---:|---:|---:|---:|---|
| `tiquetes-service` | `co.edu.univalle.tiquetes.domain` | 381 | 392 | **97.19 %** | 57 s (Maven: 32.8 s) | 0 | Sí |
| `plazos-service` | `co.edu.univalle.plazos.domain` | 115 | 118 | **97.46 %** | 44 s | 0 | Sí |

## 2. Demostración con error deliberado en el cálculo del vencimiento

Se inyectó un error deliberado de una línea en [`CalculadoraVencimiento.java`](../../tiquetes-service/src/main/java/co/edu/univalle/tiquetes/domain/CalculadoraVencimiento.java):

```java
// Error deliberado (commit 392158c, luego revertido):
return fechaCreacion.plusHours(horasRespuesta + 1);
```

Al ejecutar `mvn -B verify` en CI, el conjunto de pruebas falló de inmediato en **7 pruebas**, identificando exactamente la regla violada en `CalculadoraVencimientoTest`:

```text
[ERROR] Failures:
[ERROR]   CalculadoraVencimientoTest.elVencimientoPuedePasarAlDiaSiguiente:34 expected: <2026-12-02T22:00> but was: <2026-12-02T23:00>
[ERROR]   CalculadoraVencimientoTest.sumaLasHorasDeRespuestaALaFechaDeCreacion:25 expected: <2026-12-01T12:00> but was: <2026-12-01T13:00>
[ERROR]   TiqueteServiceRf03Test.hardwareCriticaVenceSegunLaTabla:52 expected: <4> but was: <5>
[ERROR]   TiqueteServiceRf03Test.redAltaVenceSegunLaTabla:57 expected: <8> but was: <9>
[ERROR]   TiqueteServiceRf03Test.softwareBajaVenceSegunLaTabla:62 expected: <72> but was: <73>
[ERROR]   TiqueteServiceRq01Test.conPlazosArribaElReporteQuedaCalculado:75 expected: <8> but was: <9>
[ERROR]   TiqueteServiceRq01Test.cuandoPlazosVuelveElReintentoCompletaLosPendientes:92 expected: <2026-12-07T12:27:44.476663958> but was: <2026-12-07T13:27:44.476663958>
[ERROR] Tests run: 97, Failures: 7, Errors: 0, Skipped: 0
```

Tras capturar la evidencia, se revirtió el error deliberado y el pipeline volvió a pasar en verde con el umbral `jacoco:check` (`>= 0.70`).
