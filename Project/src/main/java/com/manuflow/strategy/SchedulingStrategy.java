package com.manuflow.strategy;

import com.manuflow.dto.OrderDtos.ScheduledOrderItem;
import com.manuflow.model.ProductionOrder;

import java.util.List;

/**
 * Day 05 & Day 25: Interface for interchangeable scheduling strategies.
 */
public interface SchedulingStrategy {

    String policyName();

    List<ScheduledOrderItem> schedule(List<ProductionOrder> orders);
}
