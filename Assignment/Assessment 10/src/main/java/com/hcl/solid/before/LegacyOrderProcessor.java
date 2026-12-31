package com.hcl.solid.before;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * BEFORE REFACTORING (Violates Single Responsibility & Dependency Inversion Principles).
 *
 * This class has 3 distinct reasons to change:
 * 1. Validation rules change (customer email, amount checks).
 * 2. Database persistence changes (moving from Map/JDBC to JPA).
 * 3. Email delivery changes (SMTP vs SendGrid/SMS).
 */
public class LegacyOrderProcessor {

    private final Map<String, BigDecimal> databaseTable = new HashMap<>();

    public void processOrder(String orderId, String customerEmail, BigDecimal amount) {
        // Responsibility 1: Validation
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (customerEmail == null || !customerEmail.contains("@")) {
            throw new IllegalArgumentException("Valid email is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }

        // Responsibility 2: Database access (tightly coupled to HashMap/SQL)
        databaseTable.put(orderId, amount);
        System.out.println("[LEGACY DB] Saved order " + orderId + " amount=" + amount);

        // Responsibility 3: Email sending (tightly coupled to SMTP logic)
        System.out.println("[LEGACY SMTP] Sending confirmation email to " + customerEmail
                + " for order " + orderId);
    }
}
