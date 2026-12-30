#!/usr/bin/env bash
# =============================================================================
# MotoTaller Platform - detener-servicios.sh
# Detiene de forma ordenada las 5 aplicaciones Spring Boot de la plataforma.
# =============================================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="$ROOT_DIR/logs"

SERVICIOS=(
  "portal-web:8080"
  "facturacion-service:8084"
  "catalogo-service:8083"
  "mecanicos-service:8082"
  "clientes-vehiculos-service:8081"
)

for item in "${SERVICIOS[@]}"; do
  APP="${item%%:*}"
  PORT="${item##*:}"
  PID_FILE="$LOG_DIR/$APP.pid"
  if [[ -f "$PID_FILE" ]]; then
    PID="$(cat "$PID_FILE")"
    if kill -0 "$PID" 2>/dev/null; then
      echo "[MotoTaller] Deteniendo $APP (PID $PID, puerto $PORT) ..."
      kill "$PID" 2>/dev/null || true
    fi
    rm -f "$PID_FILE"
  fi
  if command -v fuser >/dev/null 2>&1; then
    fuser -k "${PORT}/tcp" >/dev/null 2>&1 || true
  fi
done

echo "[MotoTaller] Servicios detenidos."
