package com.manuflow.model;

import java.math.BigDecimal;

public record MaterialConsumption(
        Long consumptionId,
        Long productionEntryId,
        Long materialId,
        BigDecimal consumedQuantity
) {}
