package de.demo.scdf.fulfillmentprocessor.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Zentrales Event-Objekt, das durch die gesamte Stream-Pipeline weitergereicht wird.
 * Jeder Processor fügt Statusinformationen hinzu, ohne das Objekt zu ersetzen.
 *
 * <p>Dieses Record ist das gemeinsame Datenmodell aller Stream-Applikationen.
 * In einem echten Projekt würde es in ein separates Maven-Modul ausgelagert werden.
 */
public record OrderEvent(
        String orderId,
        String customerId,
        List<OrderItem> items,
        BigDecimal totalAmount,
        OrderStatus status,
        String errorReason,
        Instant createdAt,
        Instant updatedAt,

        // Felder für Demo-Simulation
        boolean simulatePaymentFailure,
        boolean simulateStockShortage
) {
    /**
     * Factory-Methode für eine neue Bestellung (initialer Status: PLACED).
     */
    public static OrderEvent newOrder(String customerId, List<OrderItem> items,
                                      BigDecimal totalAmount,
                                      boolean simulatePaymentFailure,
                                      boolean simulateStockShortage) {
        return new OrderEvent(
                UUID.randomUUID().toString(),
                customerId,
                items,
                totalAmount,
                OrderStatus.PLACED,
                null,
                Instant.now(),
                Instant.now(),
                simulatePaymentFailure,
                simulateStockShortage
        );
    }

    /**
     * Gibt eine Kopie dieses Events mit aktualisiertem Status zurück.
     */
    public OrderEvent withStatus(OrderStatus newStatus) {
        return new OrderEvent(orderId, customerId, items, totalAmount,
                newStatus, errorReason, createdAt, Instant.now(),
                simulatePaymentFailure, simulateStockShortage);
    }

    /**
     * Gibt eine Kopie dieses Events mit aktualisiertem Status und Fehlergrund zurück.
     */
    public OrderEvent withFailure(OrderStatus failedStatus, String reason) {
        return new OrderEvent(orderId, customerId, items, totalAmount,
                failedStatus, reason, createdAt, Instant.now(),
                simulatePaymentFailure, simulateStockShortage);
    }

    public record OrderItem(String productId, String productName, int quantity, BigDecimal unitPrice) {}
}

