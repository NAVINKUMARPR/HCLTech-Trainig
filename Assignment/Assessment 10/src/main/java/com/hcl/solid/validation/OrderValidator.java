package com.hcl.solid.validation;

import com.hcl.solid.model.OrderRequest;
import java.math.BigDecimal;

/**
 * Single Responsibility: validates incoming order data.
 */
public class OrderValidator {

    public void validate(OrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("OrderRequest must not be null");
        }
        if (request.orderId() == null || request.orderId().isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        if (request.customerEmail() == null || !request.customerEmail().contains("@")) {
            throw new IllegalArgumentException("Valid customerEmail is required");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than 0");
        }
    }
}
