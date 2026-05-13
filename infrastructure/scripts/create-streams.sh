#!/usr/bin/env bash
# =============================================================================
# create-streams.sh
# Erstellt und deployed den Order-Fulfillment-Stream im SCDF-Server.
#
# Voraussetzung:
#   - register-apps.sh wurde bereits ausgeführt
#   - SCDF-Server + Skipper laufen
#
# Verwendung:
#   chmod +x create-streams.sh
#   ./create-streams.sh
# =============================================================================

set -euo pipefail

SCDF_SERVER="http://localhost:9393"
STREAM_NAME="order-fulfillment-stream"

echo "==> Erstelle Stream: ${STREAM_NAME}"

# Stream-DSL:
# order-source | payment-processor | inventory-processor | fulfillment-processor | order-sink
# notification-sink hört parallel auf das finale orders.status Topic (parallel tap)

STREAM_DSL="order-source | payment-processor | inventory-processor | fulfillment-processor | order-sink"

# Stream anlegen
curl -s -X POST "${SCDF_SERVER}/streams/definitions" \
  --data "name=${STREAM_NAME}" \
  --data-urlencode "definition=${STREAM_DSL}" \
  --data "description=Order Fulfillment Demo Stream" \
  -o /dev/null -w "Stream angelegt – HTTP-Status: %{http_code}\n"

# Notification-Sink als separaten Stream (konsumiert dasselbe finale Topic)
NOTIFICATION_STREAM="order-notification-stream"
NOTIFICATION_DSL=":orders.status > notification-sink"

curl -s -X POST "${SCDF_SERVER}/streams/definitions" \
  --data "name=${NOTIFICATION_STREAM}" \
  --data-urlencode "definition=${NOTIFICATION_DSL}" \
  --data "description=Notification Sink Stream (Tap auf orders.status)" \
  -o /dev/null -w "Notification-Stream angelegt – HTTP-Status: %{http_code}\n"

echo ""
echo "==> Streams angelegt. Jetzt deployen..."

# Haupt-Stream deployen
curl -s -X POST "${SCDF_SERVER}/streams/deployments/${STREAM_NAME}" \
  -H "Content-Type: application/json" \
  -d '{
    "app.order-source.spring.kafka.bootstrap-servers": "kafka:29092",
    "app.payment-processor.spring.kafka.bootstrap-servers": "kafka:29092",
    "app.inventory-processor.spring.kafka.bootstrap-servers": "kafka:29092",
    "app.fulfillment-processor.spring.kafka.bootstrap-servers": "kafka:29092",
    "app.order-sink.spring.kafka.bootstrap-servers": "kafka:29092",
    "app.order-sink.spring.datasource.url": "jdbc:postgresql://postgres:5432/orderdb"
  }' \
  -o /dev/null -w "Haupt-Stream deployed – HTTP-Status: %{http_code}\n"

# Notification-Stream deployen
curl -s -X POST "${SCDF_SERVER}/streams/deployments/${NOTIFICATION_STREAM}" \
  -H "Content-Type: application/json" \
  -d '{
    "app.notification-sink.spring.kafka.bootstrap-servers": "kafka:29092"
  }' \
  -o /dev/null -w "Notification-Stream deployed – HTTP-Status: %{http_code}\n"

echo ""
echo "==> Fertig! Streams werden gestartet."
echo "    Fortschritt: ${SCDF_SERVER}/dashboard"
