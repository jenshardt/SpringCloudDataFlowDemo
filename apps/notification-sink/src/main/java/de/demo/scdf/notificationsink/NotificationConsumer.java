package de.demo.scdf.notificationsink;

import de.demo.scdf.notificationsink.model.OrderEvent;
import de.demo.scdf.notificationsink.model.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

/**
 * Spring Cloud Stream Sink – simuliert Benachrichtigungen an den Kunden.
 *
 * <p>In einer echten Anwendung würde hier ein E-Mail- oder Push-Dienst aufgerufen.
 * Für die Demo werden die Benachrichtigungen als strukturierte Log-Ausgaben dargestellt,
 * die im SCDF-Dashboard und in den Container-Logs sichtbar sind.
 */
@Slf4j
@Configuration
public class NotificationConsumer {

    @Bean
    public Consumer<OrderEvent> sendNotification() {
        return event -> {
            String message = buildNotificationMessage(event);
            if (message != null) {
                log.info("[notification-sink] NOTIFICATION → {}", message);
            }
        };
    }

    private String buildNotificationMessage(OrderEvent event) {
        return switch (event.status()) {
            case ORDER_SHIPPED ->
                "Sehr geehrte/r Kunde/Kundin %s, Ihre Bestellung %s wurde versandt!".formatted(
                    event.customerId(), event.orderId());
            case ORDER_FAILED ->
                "Sehr geehrte/r Kunde/Kundin %s, Ihre Bestellung %s konnte leider nicht bearbeitet werden. Grund: %s".formatted(
                    event.customerId(), event.orderId(), event.errorReason());
            case PAYMENT_DECLINED ->
                "Ihre Zahlung für Bestellung %s wurde abgelehnt.".formatted(event.orderId());
            default -> null; // Zwischenstatus werden nicht benachrichtigt
        };
    }
}
