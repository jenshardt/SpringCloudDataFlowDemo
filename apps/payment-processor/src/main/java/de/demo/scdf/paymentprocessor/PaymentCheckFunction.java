package de.demo.scdf.paymentprocessor;

import de.demo.scdf.paymentprocessor.model.OrderEvent;
import de.demo.scdf.paymentprocessor.model.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * Spring Cloud Stream Processor für die Zahlungsprüfung.
 *
 * <p>Das Bean {@code paymentCheck} wird automatisch an das konfigurierte
 * Kafka-Binding gebunden. Spring Cloud Stream mapped den Funktionsnamen
 * auf Input- und Output-Topics.
 *
 * <p>Simulationslogik:
 * - Wenn {@code simulatePaymentFailure=true} im Event → PAYMENT_DECLINED
 * - Andernfalls → PAYMENT_APPROVED
 */
@Slf4j
@Configuration
public class PaymentCheckFunction {

    @Bean
    public Function<OrderEvent, OrderEvent> paymentCheck() {
        return event -> {
            log.info("[payment-processor] Processing order [{}] status={}", event.orderId(), event.status());

            if (event.simulatePaymentFailure()) {
                log.warn("[payment-processor] Payment declined for order [{}]", event.orderId());
                return event.withFailure(OrderStatus.PAYMENT_DECLINED, "Simulierter Zahlungsfehler");
            }

            log.info("[payment-processor] Payment approved for order [{}]", event.orderId());
            return event.withStatus(OrderStatus.PAYMENT_APPROVED);
        };
    }
}
