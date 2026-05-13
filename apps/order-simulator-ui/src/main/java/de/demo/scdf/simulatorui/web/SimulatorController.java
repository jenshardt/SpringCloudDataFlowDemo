package de.demo.scdf.simulatorui.web;

import de.demo.scdf.simulatorui.domain.OrderStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Thymeleaf-Controller für die Demo-Oberfläche.
 *
 * <p>Delegiert Bestellanfragen an den order-source Service via REST.
 * Liest den Bestellstatus direkt aus der Datenbank (Read Model).
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class SimulatorController {

    private final OrderStatusRepository orderStatusRepository;
    private final RestClient.Builder restClientBuilder;

    // -------------------------------------------------------------------------
    // Dashboard
    // -------------------------------------------------------------------------

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("orders", orderStatusRepository.findAllOrderedByCreatedAtDesc());
        model.addAttribute("orderRequest", new OrderRequest("customer-001",
                List.of(new OrderItemRequest("PROD-1", "Demo Produkt", 1, new BigDecimal("29.99"))),
                new BigDecimal("29.99"), false, false));
        return "dashboard";
    }

    // -------------------------------------------------------------------------
    // Bestellung aufgeben
    // -------------------------------------------------------------------------

    @PostMapping("/orders")
    public String placeOrder(@ModelAttribute OrderRequest request, Model model) {
        try {
            RestClient client = restClientBuilder.baseUrl("http://order-source:8081").build();

            var response = client.post()
                    .uri("/orders")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toEntity(Map.class);

            log.info("Order placed: {}", response.getBody());
            model.addAttribute("successMessage", "Bestellung aufgegeben: " + response.getBody().get("orderId"));
        } catch (Exception e) {
            log.error("Failed to place order", e);
            model.addAttribute("errorMessage", "Fehler beim Aufgeben der Bestellung: " + e.getMessage());
        }

        model.addAttribute("orders", orderStatusRepository.findAllOrderedByCreatedAtDesc());
        model.addAttribute("orderRequest", request);
        return "dashboard";
    }

    // -------------------------------------------------------------------------
    // Vordefinierte Szenarien
    // -------------------------------------------------------------------------

    @PostMapping("/scenarios/happy-path")
    public String scenarioHappyPath() {
        placeScenario(false, false, "Happy-Path Kunde");
        return "redirect:/";
    }

    @PostMapping("/scenarios/payment-failure")
    public String scenarioPaymentFailure() {
        placeScenario(true, false, "Testkunde (Zahlung schlägt fehl)");
        return "redirect:/";
    }

    @PostMapping("/scenarios/stock-shortage")
    public String scenarioStockShortage() {
        placeScenario(false, true, "Testkunde (Artikel nicht vorrätig)");
        return "redirect:/";
    }

    // -------------------------------------------------------------------------
    // Hilfsmethoden
    // -------------------------------------------------------------------------

    private void placeScenario(boolean paymentFailure, boolean stockShortage, String customerId) {
        try {
            RestClient client = restClientBuilder.baseUrl("http://order-source:8081").build();
            var request = new OrderRequest(
                    customerId,
                    List.of(new OrderItemRequest("PROD-DEMO", "Demo Artikel", 2, new BigDecimal("49.99"))),
                    new BigDecimal("99.98"),
                    paymentFailure,
                    stockShortage
            );
            client.post().uri("/orders").contentType(MediaType.APPLICATION_JSON).body(request).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.error("Scenario failed", e);
        }
    }

    // -------------------------------------------------------------------------
    // DTOs
    // -------------------------------------------------------------------------

    public record OrderRequest(
            String customerId,
            List<OrderItemRequest> items,
            BigDecimal totalAmount,
            boolean simulatePaymentFailure,
            boolean simulateStockShortage
    ) {}

    public record OrderItemRequest(String productId, String productName, int quantity, BigDecimal unitPrice) {}
}
