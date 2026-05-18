#!/usr/bin/env bash
# =============================================================================
# register-apps.sh
# Registriert alle Custom-Apps beim SCDF-Server.
#
# Voraussetzung:
#   - SCDF-Server läuft unter http://localhost:9393
#   - Alle Apps wurden gebaut und als Docker Images getaggt
#     (z.B. via: mvn clean package && docker build ...)
#
# Verwendung:
#   chmod +x register-apps.sh
#   ./register-apps.sh
# =============================================================================

set -euo pipefail

SCDF_SERVER="http://localhost:9393"
VERSION="1.0.0-SNAPSHOT"

echo "==> Registriere Apps beim SCDF-Server: ${SCDF_SERVER}"

# Hilfsfunktion
register_app() {
  local type=$1    # source | processor | sink | task
  local name=$2
  local uri=$3

  echo "  Registriere [${type}] ${name}..."
  curl -s -X POST "${SCDF_SERVER}/apps/${type}/${name}" \
    --data-urlencode "uri=${uri}" \
    -o /dev/null -w "    HTTP-Status: %{http_code}\n"
}

# -----------------------------------------------------------------------------
# Stream-Apps
# -----------------------------------------------------------------------------
register_app "source"    "order-source"          "docker://scdf-demo/order-source:${VERSION}"
register_app "processor" "payment-processor"     "docker://scdf-demo/payment-processor:${VERSION}"
register_app "processor" "inventory-processor"   "docker://scdf-demo/inventory-processor:${VERSION}"
register_app "processor" "fulfillment-processor" "docker://scdf-demo/fulfillment-processor:${VERSION}"
register_app "sink"      "order-sink"            "docker://scdf-demo/order-sink:${VERSION}"
register_app "sink"      "notification-sink"     "docker://scdf-demo/notification-sink:${VERSION}"

# -----------------------------------------------------------------------------
# Task
# -----------------------------------------------------------------------------
register_app "task"      "report-task"           "docker://scdf-demo/report-task:${VERSION}"

echo ""
echo "==> Alle Apps registriert."
echo "    Dashboard: ${SCDF_SERVER}/dashboard"
