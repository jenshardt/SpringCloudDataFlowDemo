package de.demo.scdf.ordersink;

import de.demo.scdf.ordersink.model.OrderEvent;
import de.demo.scdf.ordersink.persistence.OrderRecord;
import de.demo.scdf.ordersink.persistence.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/**
 * Spring Cloud Stream Sink – persistiert den finalen Bestellstatus.
 *
 * <p>Empfängt alle Events vom Topic {@code orders.status} und schreibt
 * den aktuellen Zustand per Upsert in die Datenbank.
 * Dadurch sieht die Simulator-UI immer den neuesten Stand (Read Model).
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class OrderPersistenceConsumer {

    private final OrderRepository orderRepository;

    @Bean
    public Consumer<OrderEvent> persistOrder() {
        return event -> {
            log.info("[order-sink] Persisting order [{}] with status={}", event.orderId(), event.status());

            OrderRecord record = orderRepository.findById(event.orderId())
                    .orElse(new OrderRecord());

            record.setOrderId(event.orderId());
            record.setCustomerId(event.customerId());
            record.setStatus(event.status().name());
            record.setTotalAmount(event.totalAmount());
            record.setErrorReason(event.errorReason());
            record.setCreatedAt(event.createdAt());
            record.setUpdatedAt(event.updatedAt());

            orderRepository.save(record);
            log.info("[order-sink] Order [{}] saved with status={}", event.orderId(), event.status());
        };
    }
}
