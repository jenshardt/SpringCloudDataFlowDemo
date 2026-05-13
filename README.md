# Spring Cloud Data Flow Demo – Order Fulfillment

Demo-Anwendung zur praxisnahen Einführung in **Spring Cloud Data Flow (SCDF)** und **Event Modelling**
anhand eines realistischen Bestellabwicklungs-Szenarios. Alle Dienste laufen lokal via Docker Desktop.

---

## Überblick

Eine Bestellung durchläuft eine SCDF-Stream-Pipeline mit mehreren eigenständigen Spring Boot-Applikationen:

```
[Order Simulator UI]
        │ POST /orders
        ▼
[order-source]  →  orders.placed  →  [payment-processor]  →  orders.payment-checked
                                              │
                                  →  [inventory-processor] →  orders.inventory-checked
                                              │
                                  →  [fulfillment-processor] → orders.status
                                                                      │
                                                          ┌───────────┴───────────┐
                                                    [order-sink]       [notification-sink]
                                                    (PostgreSQL)           (Log)
```

**SCDF Task** (manuell startbar): `report-task` – Tagesbericht aller Bestellungen

---

## Schnellstart

### Voraussetzungen

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) installiert und gestartet
- Java 17+, Maven 3.9+

### 1. Infrastruktur starten

```bash
cd infrastructure
docker compose up -d
```

Warte ca. 60 Sekunden, bis alle Dienste hochgefahren sind.

| Dienst | URL |
|---|---|
| SCDF Dashboard | http://localhost:9393/dashboard |
| Kafka UI | http://localhost:8090 |
| Order Simulator UI | http://localhost:8080 *(nach App-Build)* |

### 2. Apps bauen und Docker-Images erstellen

Das mitgelieferte Build-Skript übernimmt Maven-Build und Docker-Build in einem Schritt:

```bash
# Im Projektroot:
chmod +x build.sh
./build.sh               # inkl. Tests
./build.sh --skip-tests  # ohne Tests (schneller für die erste Demo)
```

Das Skript führt folgende Schritte aus:
1. `mvn clean package` für alle Module
2. `docker build` für alle 8 Apps (`scdf-demo/<app>:1.0.0-SNAPSHOT`)

### 3. Apps in SCDF registrieren und Streams anlegen

```bash
cd infrastructure/scripts
chmod +x register-apps.sh create-streams.sh
./register-apps.sh
./create-streams.sh
```

### 4. Simulator UI starten

```bash
docker compose --profile apps up -d order-simulator-ui
```

Öffne http://localhost:8080 und starte ein Demo-Szenario.

---

## Projektstruktur

```
SpringCloudDataFlowDemo/
├── pom.xml                          # Maven Parent POM
├── docs/                            # Dokumentation
│   ├── README.md                    # Dokumentations-Index
│   ├── architecture/
│   │   ├── c4-context.puml          # C4 Kontext-Diagramm
│   │   ├── c4-container.puml        # C4 Container-Diagramm
│   │   ├── c4-component-stream.puml # C4 Komponenten-Diagramm (Stream-Pipeline)
│   │   └── decisions/               # Architecture Decision Records (ADRs)
│   └── event-modelling/
│       └── event-model.md           # Event-Timeline & Zustandsautomat
├── infrastructure/
│   ├── docker-compose.yml           # Lokale Infrastruktur (Kafka, PostgreSQL, SCDF)
│   ├── init-db.sql                  # Datenbankinitialisierung
│   └── scripts/
│       ├── register-apps.sh         # SCDF App-Registrierung
│       └── create-streams.sh        # Stream-Definition und Deployment
└── apps/
    ├── order-source/                # Source: REST → Kafka
    ├── payment-processor/           # Processor: Zahlungsprüfung
    ├── inventory-processor/         # Processor: Lagerprüfung
    ├── fulfillment-processor/       # Processor: Versandauslösung
    ├── order-sink/                  # Sink: PostgreSQL-Persistenz
    ├── notification-sink/           # Sink: Benachrichtigungs-Log
    ├── report-task/                 # SCDF Task: Tagesbericht (Spring Batch)
    └── order-simulator-ui/          # Demo-UI (Spring Boot + Thymeleaf)
```

---

## Demo-Szenarien

| Szenario | Beschreibung | Endstatus |
|---|---|---|
| **Happy Path** | Normale Bestellung | `ORDER_SHIPPED` |
| **Zahlung fehlgeschlagen** | `simulatePaymentFailure=true` | `ORDER_FAILED` |
| **Nicht auf Lager** | `simulateStockShortage=true` | `ORDER_FAILED` |
| **Tagesbericht** | SCDF Task manuell starten | Batch-Log |

---

## Dokumentation

Vollständige Architektur-Dokumentation: [docs/README.md](docs/README.md)

Diagramme werden mit [PlantUML](https://plantuml.com/) gerendert.
VS Code Extension empfohlen: [PlantUML](https://marketplace.visualstudio.com/items?itemName=jebbs.plantuml) (`Alt+D` für Vorschau).
