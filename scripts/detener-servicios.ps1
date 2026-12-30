# =============================================================================
# MotoTaller Platform - detener-servicios.ps1
# Detiene los procesos que escuchan en los puertos 8080, 8081, 8082, 8083 y 8084.
# =============================================================================

$Puertos = @(8080, 8084, 8083, 8082, 8081)

foreach ($Puerto in $Puertos) {
    $Conexiones = Get-NetTCPConnection -LocalPort $Puerto -State Listen -ErrorAction SilentlyContinue
    if ($Conexiones) {
        $Pids = $Conexiones | Select-Object -ExpandProperty OwningProcess -Unique
        foreach ($ProcId in $Pids) {
            Write-Host "Deteniendo proceso PID $ProcId en el puerto $Puerto ..." -ForegroundColor Yellow
            Stop-Process -Id $ProcId -Force -ErrorAction SilentlyContinue
        }
    } else {
        Write-Host "Puerto $Puerto libre (sin proceso activo)." -ForegroundColor DarkGray
    }
}

Write-Host "`nTodos los servicios MotoTaller han sido detenidos." -ForegroundColor Green
