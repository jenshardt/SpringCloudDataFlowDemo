package de.demo.scdf.fulfillmentprocessor.model;

/**
 * Zustandsautomat einer Bestellung.
 * Jeder Processor in der Pipeline darf den Status nur in eine definierte Folgerichtung ändern.
 *
 * <pre>
 * PLACED → PAYMENT_APPROVED → STOCK_RESERVED → ORDER_SHIPPED
 *       ↘ PAYMENT_DECLINED ↘ STOCK_INSUFFICIENT
 *                  ↘ ORDER_FAILED
 * </pre>
 */
public enum OrderStatus {

    /** Bestellung wurde aufgegeben und als Event publiziert. */
    PLACED,

    /** Zahlung wurde erfolgreich geprüft. */
    PAYMENT_APPROVED,

    /** Zahlung wurde abgelehnt – Endstatus (Fehler). */
    PAYMENT_DECLINED,

    /** Lagerbestand wurde erfolgreich reserviert. */
    STOCK_RESERVED,

    /** Artikel nicht verfügbar – Endstatus (Fehler). */
    STOCK_INSUFFICIENT,

    /** Versandauftrag wurde erstellt – Endstatus (Erfolg). */
    ORDER_SHIPPED,

    /** Allgemeiner Fehlerstatus mit Angabe des Grunds via errorReason. */
    ORDER_FAILED
}

