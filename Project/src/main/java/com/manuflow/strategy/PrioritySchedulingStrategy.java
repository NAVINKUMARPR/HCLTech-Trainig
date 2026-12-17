package com.manuflow.strategy;

import com.manuflow.dto.OrderDtos.ScheduledOrderItem;
import com.manuflow.model.ProductionOrder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Day 25: Alternative SchedulingStrategy selected via @Qualifier("priorityScheduler").
 */
@Component("priorityScheduler")
public class PrioritySchedulingStrategy implements SchedulingStrategy {

    @Override
    public String policyName() {
        return "PRIORITY";
    }

    @Override
    public List<ScheduledOrderItem> schedule(List<ProductionOrder> orders) {
        List<ProductionOrder> sorted = orders.stream()
                .sorted(Comparator.comparingInt(ProductionOrder::priority)
                        .thenComparing(ProductionOrder::plannedEnd))
                .toList();

        List<ScheduledOrderItem> result = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            ProductionOrder po = sorted.get(i);
            result.add(new ScheduledOrderItem(
                    i + 1,
                    po.productionOrderId(),
                    po.customerOrderId(),
                    po.priority(),
                    po.plannedQuantity(),
                    po.plannedEnd(),
                    po.status(),
                    policyName()
            ));
        }
        return result;
    }
}
