package de.demo.scdf.fulfillmentprocessor;

import de.demo.scdf.fulfillmentprocessor.model.OrderEvent;
import de.demo.scdf.fulfillmentprocessor.model.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * Spring Cloud Stream Processor für die Versandauslösung.
 *
 * <p>Nur Events mit Status {@link OrderStatus#STOCK_RESERVED} werden aktiv verarbeitet.
 * Alle anderen Status (Fehlerfälle aus vorherigen Stufen) werden zu {@link OrderStatus#ORDER_FAILED}
 * konsolidiert, damit der Sink immer einen finalen Status erhält.
 */
@Slf4j
@Configuration
public class FulfillmentFunction {

    @Bean
    public Function<OrderEvent, OrderEvent> fulfillmentProcess() {
        return event -> {
            log.info("[fulfillment-processor] Processing order [{}] status={}", event.orderId(), event.status());

            if (event.status() == OrderStatus.STOCK_RESERVED) {
                log.info("[fulfillment-processor] Shipment created for order [{}]", event.orderId());
                return event.withStatus(OrderStatus.ORDER_SHIPPED);
            }

            // Alle nicht-erfolgreichen Vorzustände zu ORDER_FAILED konsolidieren
            String reason = event.errorReason() != null ? event.errorReason() : "Fehler in vorgelagerter Stufe: " + event.status();
            log.warn("[fulfillment-processor] Order [{}] failed: {}", event.orderId(), reason);
            return event.withFailure(OrderStatus.ORDER_FAILED, reason);
        };
    }
}
