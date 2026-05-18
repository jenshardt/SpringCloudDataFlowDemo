package de.demo.scdf.simulatorui.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Read Model: Persistierter Bestellstatus.
 * Wird von order-sink beschrieben und von dieser UI gelesen (CQRS-Muster).
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class OrderStatusEntity {

    @Id
    @Column(name = "order_id")
    private String orderId;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatusValue status;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "error_reason")
    private String errorReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum OrderStatusValue {
        PLACED, PAYMENT_APPROVED, PAYMENT_DECLINED,
        STOCK_RESERVED, STOCK_INSUFFICIENT,
        ORDER_SHIPPED, ORDER_FAILED
    }
}
