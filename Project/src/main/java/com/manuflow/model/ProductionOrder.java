package com.manuflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProductionOrder(
        Long productionOrderId,
        Long customerOrderId,
        Long productId,
        int plannedQuantity,
        int approvedOverrunQuantity,
        int priority,
        LocalDate plannedStart,
        LocalDate plannedEnd,
        String status,
        LocalDateTime createdAt
) {}
