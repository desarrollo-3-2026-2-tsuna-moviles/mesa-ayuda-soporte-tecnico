<#
  SCRUM-46 · Medición de RQ-01 (Disponibilidad)

  Qué hace:
    1. Obtiene un token de Keycloak para el solicitante de prueba y hace una
       consulta de calentamiento (ver paso 1 abajo).
    2. Detiene plazos-service (docker compose stop).
    3. Registra 10 reportes y mide cuánto tarda cada respuesta (debe ser < 2 s).
    4. Vuelve a levantar plazos-service y espera a que responda.
    5. Consulta los reportes hasta que todos tengan plazo (debe ser <= 60 s).
    6. Escribe la tabla de resultados en docs/mediciones/rq01-resultados.md

  Requisitos: el sistema levantado con "docker compose up --build".

  Uso (desde la raíz del repositorio):
    powershell -ExecutionPolicy Bypass -File scripts\medir-rq01.ps1
#>

param(
    [int]$Cantidad = 10,
    [string]$Usuario = "solicitante1",
    [string]$Clave = "solicitante1",
    [string]$Tiquetes = "http://localhost:8081",
    [string]$Plazos = "http://localhost:8082",
    [string]$Keycloak = "http://localhost:8080/realms/mesa-ayuda/protocol/openid-connect/token",
    [int]$EsperaMaximaSegundos = 120
)

$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $PSScriptRoot
Set-Location $raiz

function Obtener-Token {
    $respuesta = Invoke-RestMethod -Method Post -Uri $Keycloak -Body @{
        grant_type = "password"
        client_id  = "mesa-ayuda-web"
        username   = $Usuario
        password   = $Clave
    }
    return $respuesta.access_token
}

function Encabezados {
    # Se pide un token nuevo en cada uso para que no se venza durante la medición
    return @{ Authorization = "Bearer $(Obtener-Token)" }
}

Write-Host "== RQ-01 Medición de disponibilidad ==" -ForegroundColor Cyan

# ---------------------------------------------------------------- 1. Token
Write-Host "1) Obteniendo token de Keycloak para $Usuario y calentando tiquetes-service..."
# Calentamiento: la primera petición autenticada después de arrancar descarga las llaves
# de Keycloak, abre la conexión a la base de datos y compila código (JIT). Eso tarda
# varios segundos una sola vez y no tiene que ver con plazos-service, así que se hace
# ANTES de apagarlo para que la medición refleje solo el comportamiento de RQ-01.
$reloj = [System.Diagnostics.Stopwatch]::StartNew()
$null = Invoke-RestMethod -Uri "$Tiquetes/api/tiquetes?size=1" -Headers (Encabezados)
$reloj.Stop()
$calentamientoMs = $reloj.ElapsedMilliseconds
Write-Host "   consulta de calentamiento: $calentamientoMs ms"

# ---------------------------------------------------------------- 2. Detener plazos
Write-Host "2) Deteniendo plazos-service..."
docker compose stop plazos-service | Out-Null
Start-Sleep -Seconds 2

# ---------------------------------------------------------------- 3. Registrar reportes
Write-Host "3) Registrando $Cantidad reportes con plazos-service caído..."
$categorias  = @("HARDWARE", "SOFTWARE", "RED", "ACCESOS", "OTRO")
$prioridades = @("BAJA", "MEDIA", "ALTA", "CRITICA")
$resultados  = @()

for ($i = 1; $i -le $Cantidad; $i++) {
    $cuerpo = @{
        titulo      = "Medición RQ-01 #$i"
        descripcion = "Reporte de prueba registrado con plazos-service detenido"
        categoria   = $categorias[($i - 1) % $categorias.Count]
        prioridad   = $prioridades[($i - 1) % $prioridades.Count]
    } | ConvertTo-Json
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($cuerpo)
    $encabezados = Encabezados

    $reloj = [System.Diagnostics.Stopwatch]::StartNew()
    try {
        $reporte = Invoke-RestMethod -Method Post -Uri "$Tiquetes/api/tiquetes" `
            -Headers $encabezados -ContentType "application/json; charset=utf-8" -Body $bytes
        $reloj.Stop()
        $resultados += [pscustomobject]@{
            Orden          = $i
            Numero         = $reporte.numero
            RespuestaMs    = $reloj.ElapsedMilliseconds
            PlazoAlCrear   = $reporte.estadoPlazo
            HoraPlazo      = $null
            SegundosPlazo  = $null
        }
        Write-Host ("   #{0}: reporte {1} en {2} ms ({3})" -f $i, $reporte.numero, $reloj.ElapsedMilliseconds, $reporte.estadoPlazo)
    } catch {
        $reloj.Stop()
        Write-Host ("   #{0}: ERROR en {1} ms -> {2}" -f $i, $reloj.ElapsedMilliseconds, $_.Exception.Message) -ForegroundColor Red
        $resultados += [pscustomobject]@{
            Orden = $i; Numero = $null; RespuestaMs = $reloj.ElapsedMilliseconds
            PlazoAlCrear = "ERROR"; HoraPlazo = $null; SegundosPlazo = $null
        }
    }
}

# ---------------------------------------------------------------- 4. Levantar plazos
Write-Host "4) Levantando plazos-service..."
$horaArranque = Get-Date
docker compose start plazos-service | Out-Null

$horaRecuperacion = $null
while ($null -eq $horaRecuperacion) {
    try {
        # GET /api/compromisos no pide token (lo usa tiquetes-service para la cola de reintento)
        $null = Invoke-RestMethod -Uri "$Plazos/api/compromisos?categoria=RED&prioridad=ALTA" -TimeoutSec 2
        $horaRecuperacion = Get-Date
    } catch {
        if (((Get-Date) - $horaArranque).TotalSeconds -gt $EsperaMaximaSegundos) {
            throw "plazos-service no respondió en $EsperaMaximaSegundos s"
        }
        Start-Sleep -Milliseconds 500
    }
}
$arranque = [math]::Round(($horaRecuperacion - $horaArranque).TotalSeconds, 1)
Write-Host "   plazos-service responde desde las $($horaRecuperacion.ToString('HH:mm:ss')) (tardó $arranque s en arrancar)"

# ---------------------------------------------------------------- 5. Esperar los plazos
Write-Host "5) Esperando a que los reportes obtengan su plazo..."
$pendientes = @($resultados | Where-Object { $_.Numero -ne $null })
while ($pendientes.Count -gt 0) {
    $transcurrido = ((Get-Date) - $horaRecuperacion).TotalSeconds
    if ($transcurrido -gt $EsperaMaximaSegundos) { break }

    $encabezados = Encabezados
    foreach ($r in $pendientes) {
        $reporte = Invoke-RestMethod -Uri "$Tiquetes/api/tiquetes/$($r.Numero)" -Headers $encabezados
        if ($reporte.estadoPlazo -eq "CALCULADO") {
            $ahora = Get-Date
            $r.HoraPlazo = $ahora.ToString("HH:mm:ss")
            $r.SegundosPlazo = [math]::Round(($ahora - $horaRecuperacion).TotalSeconds, 1)
            Write-Host ("   reporte {0}: plazo a los {1} s" -f $r.Numero, $r.SegundosPlazo)
        }
    }
    $pendientes = @($pendientes | Where-Object { $null -eq $_.SegundosPlazo })
    if ($pendientes.Count -gt 0) { Start-Sleep -Seconds 1 }
}

# ---------------------------------------------------------------- 6. Resultados
$conNumero    = @($resultados | Where-Object { $_.Numero -ne $null })
$maxRespuesta = ($resultados | Measure-Object RespuestaMs -Maximum).Maximum
$promRespuesta = [math]::Round(($resultados | Measure-Object RespuestaMs -Average).Average, 0)
$conPlazo     = @($conNumero | Where-Object { $_.SegundosPlazo -ne $null })
$maxPlazo     = if ($conPlazo.Count -gt 0) { ($conPlazo | Measure-Object SegundosPlazo -Maximum).Maximum } else { $null }

$cumpleRegistro = ($conNumero.Count -eq $Cantidad) -and ($maxRespuesta -lt 2000)
$cumplePlazo    = ($conPlazo.Count -eq $Cantidad) -and ($maxPlazo -le 60)

$lineas = @()
$lineas += "# RQ-01 · Medición de disponibilidad"
$lineas += ""
$lineas += "Fecha: $((Get-Date).ToString('yyyy-MM-dd HH:mm'))  ·  Usuario: $Usuario  ·  Reportes: $Cantidad"
$lineas += ""
$lineas += "Procedimiento: con el sistema arriba se hizo una consulta de calentamiento ($calentamientoMs ms; la primera petición autenticada descarga las llaves de Keycloak y abre la conexión a la base de datos). Luego se detuvo plazos-service, se registraron $Cantidad reportes midiendo el tiempo de respuesta, se levantó plazos-service y se consultó cada reporte hasta que obtuvo su plazo (cola de reintento cada 10 s)."
$lineas += ""
$lineas += "| # | Número de reporte | Tiempo de respuesta (ms) | Plazo al registrar | Hora en que obtuvo el plazo | Segundos desde que plazos-service volvió |"
$lineas += "|---|---|---|---|---|---|"
foreach ($r in $resultados) {
    $numero = if ($r.Numero) { $r.Numero } else { "—" }
    $hora   = if ($r.HoraPlazo) { $r.HoraPlazo } else { "sin plazo" }
    $seg    = if ($r.SegundosPlazo -ne $null) { $r.SegundosPlazo } else { "—" }
    $lineas += "| $($r.Orden) | $numero | $($r.RespuestaMs) | $($r.PlazoAlCrear) | $hora | $seg |"
}
$lineas += ""
$lineas += "## Resumen"
$lineas += ""
$lineas += "| Criterio | Meta | Resultado | ¿Cumple? |"
$lineas += "|---|---|---|---|"
$lineas += "| Registro con plazos-service caído | 10 de 10 en menos de 2 s | $($conNumero.Count) de $Cantidad · máximo $maxRespuesta ms · promedio $promRespuesta ms | $(if ($cumpleRegistro) { 'Sí' } else { 'No' }) |"
$lineas += "| Plazo completado tras recuperarse | Todos en 60 s o menos | $($conPlazo.Count) de $Cantidad · el último a los $maxPlazo s | $(if ($cumplePlazo) { 'Sí' } else { 'No' }) |"
$lineas += ""
$lineas += "plazos-service volvió a responder a las $($horaRecuperacion.ToString('HH:mm:ss')), $arranque s después de ejecutar ``docker compose start``. Los segundos de la tabla se cuentan desde ese momento."

$carpeta = Join-Path $raiz "docs\mediciones"
New-Item -ItemType Directory -Force $carpeta | Out-Null
$archivo = Join-Path $carpeta "rq01-resultados.md"
[System.IO.File]::WriteAllLines($archivo, $lineas, (New-Object System.Text.UTF8Encoding($false)))

Write-Host ""
Write-Host "== Resultado ==" -ForegroundColor Cyan
$resultados | Format-Table Orden, Numero, RespuestaMs, PlazoAlCrear, HoraPlazo, SegundosPlazo -AutoSize
Write-Host ("Registro < 2 s: {0}   ·   Plazo <= 60 s: {1}" -f $(if ($cumpleRegistro) { "CUMPLE" } else { "NO CUMPLE" }), $(if ($cumplePlazo) { "CUMPLE" } else { "NO CUMPLE" }))
Write-Host "Tabla guardada en docs\mediciones\rq01-resultados.md"
