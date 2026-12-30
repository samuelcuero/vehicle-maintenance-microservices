# =============================================================================
# MotoTaller Platform - iniciar-servicios.ps1
# Abre una consola independiente de PowerShell por cada aplicacion Spring Boot
# respetando el orden recomendado de arranque (microservicios -> portal).
# =============================================================================

$ErrorActionPreference = "Stop"
$RootDir = Split-Path -Parent $PSScriptRoot

$Servicios = @(
    @{ Nombre = "1. clientes-vehiculos-service (:8081)"; Carpeta = "clientes-vehiculos-service" },
    @{ Nombre = "2. mecanicos-service (:8082)";          Carpeta = "mecanicos-service" },
    @{ Nombre = "3. catalogo-service (:8083)";           Carpeta = "catalogo-service" },
    @{ Nombre = "4. facturacion-service (:8084)";        Carpeta = "facturacion-service" },
    @{ Nombre = "5. portal-web (:8080)";                 Carpeta = "portal-web" }
)

foreach ($Srv in $Servicios) {
    $WorkDir = Join-Path $RootDir $Srv.Carpeta
    $Titulo = "MotoTaller - $($Srv.Nombre)"
    Write-Host "Iniciando consola independiente para $Titulo ..." -ForegroundColor Cyan
    Start-Process powershell -WorkingDirectory $WorkDir -ArgumentList @(
        "-NoExit",
        "-Command",
        "`$host.UI.RawUI.WindowTitle = '$Titulo'; .\mvnw.cmd spring-boot:run"
    )
    Start-Sleep -Seconds 3
}

Write-Host "`nSe abrieron las 5 consolas independientes. Cuando terminen de iniciar, abra http://localhost:8080" -ForegroundColor Green
