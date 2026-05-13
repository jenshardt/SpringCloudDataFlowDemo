package de.demo.scdf.inventoryprocessor;

import de.demo.scdf.inventoryprocessor.model.OrderEvent;
import de.demo.scdf.inventoryprocessor.model.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * Spring Cloud Stream Processor für die Lagerbestandsprüfung.
 *
 * <p>Nur Events mit Status {@link OrderStatus#PAYMENT_APPROVED} werden aktiv verarbeitet.
 * Events mit anderen Status (z.B. PAYMENT_DECLINED) werden unverändert weitergeleitet,
 * damit nachgelagerte Sinks alle Endstatus empfangen können.
 */
@Slf4j
@Configuration
public class InventoryCheckFunction {

    @Bean
    public Function<OrderEvent, OrderEvent> inventoryCheck() {
        return event -> {
            log.info("[inventory-processor] Processing order [{}] status={}", event.orderId(), event.status());

            if (event.status() != OrderStatus.PAYMENT_APPROVED) {
                log.debug("[inventory-processor] Skipping order [{}] – status is not PAYMENT_APPROVED", event.orderId());
                return event;
            }

            if (event.simulateStockShortage()) {
                log.warn("[inventory-processor] Stock insufficient for order [{}]", event.orderId());
                return event.withFailure(OrderStatus.STOCK_INSUFFICIENT, "Simulierter Lagerengpass");
            }

            log.info("[inventory-processor] Stock reserved for order [{}]", event.orderId());
            return event.withStatus(OrderStatus.STOCK_RESERVED);
        };
    }
}
