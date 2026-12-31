package com.hcl.assessment9.monitoring.service;

import com.hcl.assessment9.monitoring.exception.ExternalServiceException;
import com.hcl.assessment9.monitoring.exception.ResourceNotFoundException;
import com.hcl.assessment9.monitoring.logging.LogSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;
import java.time.Instant;
import java.util.Map;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private static final Map<String, Map<String, Object>> SAMPLE_ORDERS = Map.of(
            "ORD-1001", Map.of(
                    "orderId", "ORD-1001",
                    "item", "Cloud Architecture Handbook",
                    "amount", 49.99,
                    "currency", "USD",
                    "status", "SHIPPED"
            ),
            "ORD-1002", Map.of(
                    "orderId", "ORD-1002",
                    "item", "Spring Security Workshop Seat",
                    "amount", 120.00,
                    "currency", "USD",
                    "status", "CONFIRMED"
            )
    );

    public Map<String, Object> findOrderById(String orderId) {
        String safeOrderId = LogSanitizer.sanitize(orderId);
        log.debug("Looking up orderId={}", safeOrderId);

        if ("ORD-FAIL".equalsIgnoreCase(safeOrderId)) {
            // Simulate a downstream dependency timeout to demonstrate ERROR-level logging
            SocketTimeoutException cause = new SocketTimeoutException("Downstream order-service timed out after 2000ms");
            throw new ExternalServiceException("Order service is temporarily unavailable", cause);
        }

        Map<String, Object> order = SAMPLE_ORDERS.get(safeOrderId.toUpperCase());
        if (order == null) {
            log.warn("Order not found orderId={}", safeOrderId);
            throw new ResourceNotFoundException("Order not found: " + safeOrderId);
        }

        log.info("Order retrieved successfully orderId={} status={}", order.get("orderId"), order.get("status"));
        return Map.of(
                "order", order,
                "timestamp", Instant.now().toString()
        );
    }
}
