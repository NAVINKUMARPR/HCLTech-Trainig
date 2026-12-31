package com.hcl.solid.model;

import java.math.BigDecimal;

public record OrderReceipt(
        String orderId,
        String customerEmail,
        BigDecimal originalAmount,
        BigDecimal discountApplied,
        BigDecimal finalAmount,
        String strategyUsed) {
}
