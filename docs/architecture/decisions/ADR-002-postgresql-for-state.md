# ADR-002: PostgreSQL als Persistenzschicht

**Status:** Akzeptiert  
**Datum:** 2026-05-13

## Kontext

Es werden zwei Arten von Datenpersistenz benötigt:
1. **SCDF-Metadaten** (Stream-Definitionen, Task-Ausführungshistorie, etc.)
2. **Anwendungsdaten** (Bestellstatus, Bestellhistorie für Reports)

## Entscheidung

Wir verwenden **PostgreSQL 16** für beide Persistenzzwecke in separaten Datenbanken (`scdf` und `orderdb`).

## Begründung

- **SCDF-Kompatibilität:** SCDF unterstützt PostgreSQL erstklassig (JDBC-basiert)
- **Einzelner Dienst:** Ein Datenbankdienst im Docker Compose reduziert die Komplexität
- **Vertrautheit:** PostgreSQL ist weit verbreitet und gut dokumentiert
- **Read Model:** Die Simulator-UI liest Bestellstatus direkt aus PostgreSQL (CQRS-Muster sichtbar)

## Konsequenzen

- Zwei logische Datenbanken auf derselben PostgreSQL-Instanz: `scdf` und `orderdb`
- Initialisierung über `init-db.sql` beim ersten Start
- Spring Data JPA wird in `order-sink` und `order-simulator-ui` verwendet
- `report-task` verwendet Spring Batch mit PostgreSQL als Job-Repository
