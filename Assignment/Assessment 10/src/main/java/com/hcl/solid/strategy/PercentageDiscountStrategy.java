package com.hcl.solid.strategy;

import com.hcl.solid.model.OrderRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Applies a flat 10% discount on any order.
 */
public class PercentageDiscountStrategy implements DiscountStrategy {

    private static final BigDecimal TEN_PERCENT = new BigDecimal("0.10");

    @Override
    public BigDecimal calculateDiscount(OrderRequest order) {
        return order.amount().multiply(TEN_PERCENT).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String strategyName() {
        return "FLAT_10_PERCENT";
    }
}
