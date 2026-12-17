package com.manuflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerOrder(
        Long customerOrderId,
        String customerReference,
        Long productId,
        int orderedQuantity,
        LocalDate orderDate,
        LocalDate dueDate,
        String status,
        LocalDateTime createdAt
) {}
