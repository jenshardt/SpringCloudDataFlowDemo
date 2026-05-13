# Event Modelling – Order Fulfillment

## Was ist Event Modelling?

Event Modelling ist eine Methode, um ein System **ausschließlich über seine Ereignisse und Zustandsübergänge** zu beschreiben – unabhängig von technischen Details. Die Zeitleiste zeigt, was passiert (Events), wer etwas auslöst (Commands), und was sichtbar werden soll (Read Models).

Die drei Bausteine:

| Baustein | Farbe | Bedeutung |
|---|---|---|
| **Command** | Blau | Eine Absicht / ein Auftrag, der etwas auslöst |
| **Event** | Orange | Ein Fakt, der unwiderruflich eingetreten ist |
| **Read Model** | Grün | Eine Sicht auf den aktuellen Zustand (Query-Seite) |

---

## Event-Timeline: Order Fulfillment

```
Zeit →
────────────────────────────────────────────────────────────────────────────────────────

[COMMAND]              [EVENT]                [PROCESSOR]           [EVENT]
PlaceOrder        →    OrderPlaced       →    PaymentCheck     →    PaymentApproved
(Demo-UI)              (order-source)         (payment-processor)   (payment-processor)
                                              
                                         →    PaymentDeclined
                                              (payment-processor)
                                              ↓
                                         [EVENT]
                                         OrderFailed (reason: PAYMENT_DECLINED)
                                         (fulfillment-processor → order-sink)

[EVENT]                [PROCESSOR]           [EVENT]
PaymentApproved   →    InventoryCheck   →    StockReserved
                       (inventory-proc)       (inventory-proc)

                                         →    StockInsufficient
                                              (inventory-proc)
                                              ↓
                                         [EVENT]
                                         OrderFailed (reason: STOCK_INSUFFICIENT)
                                         (fulfillment-processor → order-sink)

[EVENT]                [PROCESSOR]           [EVENT]
StockReserved     →    CreateShipment   →    OrderShipped
                       (fulfillment-proc)     (fulfillment-proc)

────────────────────────────────────────────────────────────────────────────────────────
[READ MODELS]

  OrderStatus View           Bestellübersicht in der Simulator-UI
  (order-sink → PostgreSQL)  Zeigt aktuellen Status aller Bestellungen in Echtzeit

  AlertLog View              Liste aller fehlgeschlagenen Bestellungen mit Grund
  (notification-sink → Log)  Für Demo: sichtbar in Kafka UI und Application-Logs

  Daily Report               Tagesabschluss aller verarbeiteten Bestellungen
  (report-task → PostgreSQL) Batch-Job, manuell via SCDF-Dashboard startbar

────────────────────────────────────────────────────────────────────────────────────────
```

---

## Zustandsautomat: Order Status

```
                    ┌──────────────┐
                    │   PLACED     │  ← OrderPlaced Event
                    └──────┬───────┘
                           │
              ┌────────────▼────────────┐
              │     PaymentCheck        │  ← payment-processor
              └────────────┬────────────┘
                 ┌─────────┴──────────┐
                 ▼                    ▼
    ┌─────────────────┐    ┌──────────────────┐
    │ PAYMENT_APPROVED│    │ PAYMENT_DECLINED  │
    └────────┬────────┘    └────────┬─────────┘
             │                      │
             │              ┌───────▼──────┐
             │              │ ORDER_FAILED  │
             │              └──────────────┘
             │
    ┌────────▼────────────┐
    │   InventoryCheck    │  ← inventory-processor
    └────────┬────────────┘
        ┌────┴───────┐
        ▼            ▼
┌───────────────┐  ┌──────────────────┐
│ STOCK_RESERVED│  │STOCK_INSUFFICIENT│
└───────┬───────┘  └────────┬─────────┘
        │                   │
        │          ┌────────▼──────┐
        │          │ ORDER_FAILED   │
        │          └───────────────┘
        │
┌───────▼──────────────┐
│   CreateShipment      │  ← fulfillment-processor
└───────┬──────────────┘
        │
        ▼
┌──────────────┐
│ ORDER_SHIPPED │  ← Finaler Erfolgsstatus
└──────────────┘
```

---

## Kafka Topics und ihre Bedeutung

| Topic | Produzent | Konsumenten | Inhalt |
|---|---|---|---|
| `orders.placed` | order-source | payment-processor | OrderPlacedEvent: neue Bestellung |
| `orders.payment-checked` | payment-processor | inventory-processor | Event mit Status PAYMENT_APPROVED oder PAYMENT_DECLINED |
| `orders.inventory-checked` | inventory-processor | fulfillment-processor | Event mit Status STOCK_RESERVED oder STOCK_INSUFFICIENT |
| `orders.status` | fulfillment-processor | order-sink, notification-sink | Finales Event mit ORDER_SHIPPED oder ORDER_FAILED |

---

## Demo-Szenarien für die Simulation

Die Simulator-UI bietet folgende vordefinierte Szenarien:

| Szenario | Auslöser | Erwartetes Ergebnis |
|---|---|---|
| **Happy Path** | Normale Bestellung | OrderPlaced → PaymentApproved → StockReserved → OrderShipped |
| **Zahlung fehlgeschlagen** | `simulatePaymentFailure=true` | OrderPlaced → PaymentDeclined → OrderFailed |
| **Nicht auf Lager** | `simulateStockShortage=true` | OrderPlaced → PaymentApproved → StockInsufficient → OrderFailed |
| **Tagesbericht** | Manuell via SCDF-Dashboard | Batch-Task liest alle Orders des Tages aus DB |
