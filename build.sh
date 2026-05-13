#!/usr/bin/env bash
# =============================================================================
# build.sh  –  Baut alle Maven-Module und Docker-Images
#
# Verwendung:
#   ./build.sh              # Alles bauen
#   ./build.sh --skip-tests # Maven-Tests überspringen
# =============================================================================

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VERSION="1.0.0-SNAPSHOT"
IMAGE_PREFIX="scdf-demo"
MAVEN_OPTS=""

# Argumente auswerten
for arg in "$@"; do
  case $arg in
    --skip-tests) MAVEN_OPTS="-DskipTests" ;;
  esac
done

# ---------------------------------------------------------------------------
# 1. Maven Build
# ---------------------------------------------------------------------------
echo ""
echo "=========================================="
echo "  Schritt 1: Maven Build"
echo "=========================================="
cd "$ROOT_DIR"
mvn clean package $MAVEN_OPTS

# ---------------------------------------------------------------------------
# 2. Docker Images bauen
# ---------------------------------------------------------------------------
echo ""
echo "=========================================="
echo "  Schritt 2: Docker Images bauen"
echo "=========================================="

APPS=(
  "order-source"
  "payment-processor"
  "inventory-processor"
  "fulfillment-processor"
  "order-sink"
  "notification-sink"
  "report-task"
  "order-simulator-ui"
)

for app in "${APPS[@]}"; do
  echo ""
  echo "  --> docker build: ${IMAGE_PREFIX}/${app}:${VERSION}"
  docker build \
    -t "${IMAGE_PREFIX}/${app}:${VERSION}" \
    "${ROOT_DIR}/apps/${app}"
done

# ---------------------------------------------------------------------------
# 3. Zusammenfassung
# ---------------------------------------------------------------------------
echo ""
echo "=========================================="
echo "  Build erfolgreich abgeschlossen"
echo "=========================================="
echo ""
echo "Erstellte Images:"
docker images --filter "reference=${IMAGE_PREFIX}/*" \
  --format "  {{.Repository}}:{{.Tag}}  ({{.Size}})"

echo ""
echo "Nächste Schritte:"
echo "  1. Infrastruktur starten:  cd infrastructure && docker compose up -d"
echo "  2. Apps registrieren:      cd infrastructure/scripts && ./register-apps.sh"
echo "  3. Streams anlegen:        cd infrastructure/scripts && ./create-streams.sh"
echo "  4. Simulator UI starten:   docker compose --profile apps up -d order-simulator-ui"
echo "  5. Demo öffnen:            http://localhost:8080"
