#!/usr/bin/env bash
# =============================================================================
# MotoTaller Platform - iniciar-servicios.sh
# Arranca las 5 aplicaciones Spring Boot de forma independiente en Linux/Bash,
# registrando la salida de consola individual de cada proceso en ./logs/
# =============================================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="$ROOT_DIR/logs"
mkdir -p "$LOG_DIR"

SERVICIOS=(
  "clientes-vehiculos-service:8081"
  "mecanicos-service:8082"
  "catalogo-service:8083"
  "facturacion-service:8084"
  "portal-web:8080"
)

for item in "${SERVICIOS[@]}"; do
  APP="${item%%:*}"
  PORT="${item##*:}"
  echo "[MotoTaller] Iniciando $APP en el puerto $PORT ..."
  (
    cd "$ROOT_DIR/$APP"
    nohup ./mvnw spring-boot:run > "$LOG_DIR/$APP.log" 2>&1 &
    echo $! > "$LOG_DIR/$APP.pid"
  )
  sleep 2
done

echo ""
echo "[MotoTaller] Procesos lanzados. Logs individuales disponibles en: $LOG_DIR/*.log"
echo "[MotoTaller] Para monitorear consolas: tail -f \"$LOG_DIR\"/*.log"
