package com.hcl.solid.strategy;

import com.hcl.solid.model.OrderRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Applies 15% discount for orders >= 5000, or 5% otherwise.
 */
public class BulkOrderDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000");
    private static final BigDecimal HIGH_RATE = new BigDecimal("0.15");
    private static final BigDecimal BASE_RATE = new BigDecimal("0.05");

    @Override
    public BigDecimal calculateDiscount(OrderRequest order) {
        BigDecimal rate = order.amount().compareTo(THRESHOLD) >= 0 ? HIGH_RATE : BASE_RATE;
        return order.amount().multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String strategyName() {
        return "BULK_TIERED";
    }
}
