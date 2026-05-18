package de.demo.scdf.ordersource.api;

import de.demo.scdf.ordersource.model.OrderEvent;
import de.demo.scdf.ordersource.model.OrderEvent.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST-Endpunkt der Order Source.
 * Nimmt Bestellanfragen entgegen und publiziert sie als {@link OrderEvent} auf Kafka.
 *
 * <p>Verwendung des {@link StreamBridge}: Ermöglicht imperatives Senden
 * auf ein Spring Cloud Stream Binding, ohne Supplier-/Source-Boilerplate.
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private static final String OUTPUT_BINDING = "orders-placed-out-0";

    private final StreamBridge streamBridge;

    @PostMapping
    public ResponseEntity<OrderPlacedResponse> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        OrderEvent event = OrderEvent.newOrder(
                request.customerId(),
                request.items().stream()
                        .map(i -> new OrderItem(i.productId(), i.productName(), i.quantity(), i.unitPrice()))
                        .toList(),
                request.totalAmount(),
                request.simulatePaymentFailure(),
                request.simulateStockShortage()
        );

        log.info("Placing order [orderId={}] for customer [{}]", event.orderId(), event.customerId());
        streamBridge.send(OUTPUT_BINDING, event);

        return ResponseEntity.accepted().body(new OrderPlacedResponse(event.orderId(), event.status().name()));
    }

    // -------------------------------------------------------------------------
    // Request / Response DTOs
    // -------------------------------------------------------------------------

    public record PlaceOrderRequest(
            @NotBlank String customerId,
            @NotEmpty List<OrderItemRequest> items,
            @Positive BigDecimal totalAmount,
            boolean simulatePaymentFailure,
            boolean simulateStockShortage
    ) {}

    public record OrderItemRequest(
            @NotBlank String productId,
            @NotBlank String productName,
            @Positive int quantity,
            @Positive BigDecimal unitPrice
    ) {}

    public record OrderPlacedResponse(String orderId, String status) {}
}
