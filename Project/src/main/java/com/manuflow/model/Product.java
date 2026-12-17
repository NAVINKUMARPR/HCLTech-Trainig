package com.manuflow.model;

import java.time.LocalDateTime;

public record Product(
        Long productId,
        String productCode,
        String productName,
        String unitOfMeasure,
        boolean active,
        LocalDateTime createdAt
) {}
