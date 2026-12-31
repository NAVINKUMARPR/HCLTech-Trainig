package com.hcl.solid.strategy;

import com.hcl.solid.model.OrderRequest;
import java.math.BigDecimal;

/**
 * Strategy interface for interchangeable discount calculation algorithms.
 */
public interface DiscountStrategy {

    BigDecimal calculateDiscount(OrderRequest order);

    String strategyName();
}
