# Dokumentation – Spring Cloud Data Flow Demo

## Überblick

Diese Dokumentation beschreibt die Architektur und das Design der Demo-Anwendung
**Order Fulfillment mit Spring Cloud Data Flow**.

## Inhaltsverzeichnis

| Dokument | Beschreibung |
|---|---|
| [Event Modelling](./event-modelling/event-model.md) | Event-Timeline und Systemverhalten aus fachlicher Sicht |
| [C4 Kontext-Diagramm](./architecture/c4-context.puml) | Das System im Kontext seiner Umgebung |
| [C4 Container-Diagramm](./architecture/c4-container.puml) | Interne Container/Services und ihre Beziehungen |
| [C4 Komponenten-Diagramm](./architecture/c4-component-stream.puml) | SCDF-Stream-Pipeline im Detail |
| [ADR-001 – Kafka als Broker](./architecture/decisions/ADR-001-kafka-as-broker.md) | Begründung der Wahl von Kafka |
| [ADR-002 – PostgreSQL als Persistenz](./architecture/decisions/ADR-002-postgresql-for-state.md) | Begründung der Datenbankwahl |

## Diagramme rendern

Die `.puml`-Dateien sind PlantUML-Diagramme und können wie folgt gerendert werden:

- **VS Code**: Extension [PlantUML](https://marketplace.visualstudio.com/items?itemName=jebbs.plantuml) installieren, dann `Alt+D` zum Vorschau
- **Online**: [https://www.plantuml.com/plantuml](https://www.plantuml.com/plantuml)
- **CLI**: `plantuml docs/architecture/*.puml`
