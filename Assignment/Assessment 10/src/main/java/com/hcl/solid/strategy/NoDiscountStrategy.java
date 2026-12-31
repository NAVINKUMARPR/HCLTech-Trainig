package com.hcl.solid.strategy;

import com.hcl.solid.model.OrderRequest;
import java.math.BigDecimal;

public class NoDiscountStrategy implements DiscountStrategy {

    @Override
    public BigDecimal calculateDiscount(OrderRequest order) {
        return BigDecimal.ZERO.setScale(2);
    }

    @Override
    public String strategyName() {
        return "NO_DISCOUNT";
    }
}
