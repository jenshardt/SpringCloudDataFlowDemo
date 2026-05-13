# ADR-001: Kafka als Message Broker

**Status:** Akzeptiert  
**Datum:** 2026-05-13

## Kontext

Die Stream-Applikationen in Spring Cloud Data Flow benötigen einen Message Broker für die asynchrone Kommunikation zwischen Source, Processors und Sinks. Spring Cloud Stream unterstützt primär **Apache Kafka** und **RabbitMQ**.

## Entscheidung

Wir verwenden **Apache Kafka** als Message Broker.

## Begründung

| Kriterium | Kafka | RabbitMQ |
|---|---|---|
| Nachrichtenwiederholung | Ja (Log-basiert) | Begrenzt |
| Topic-Inspektion (Lernzweck) | Sehr gut (Kafka UI) | Gut (Management UI) |
| Relevanz in der Praxis | Sehr hoch (Standard für Streaming) | Hoch (Enterprise Messaging) |
| SCDF-Integration | Erstklassig | Erstklassig |
| Docker-Setup-Komplexität | Mittel (Zookeeper nötig) | Gering |

Für eine **Demo mit Lernfokus** ist Kafka die bessere Wahl, da:

1. **Kafka UI** erlaubt das direkte Beobachten von Nachrichten auf Topics – ideal um den Event-Flow zu visualisieren
2. Kafka ist in modernen Architekturen relevanter und lehrreicher
3. Die Log-Retention ermöglicht Nachrichtenwiederholung für Debugging

## Konsequenzen

- Zookeeper wird als zusätzlicher Dienst benötigt (erhöht Docker-Compose-Komplexität leicht)
- `spring-cloud-starter-stream-kafka` wird in allen Stream-Apps verwendet
- Kafka-Topics werden automatisch angelegt (`auto.create.topics.enable=true`)
