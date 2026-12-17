package com.manuflow.model;

import java.time.LocalDateTime;

public record Allocation(
        Long allocationId,
        Long productionOrderId,
        Long machineId,
        Long shiftId,
        LocalDateTime plannedStart,
        LocalDateTime plannedEnd,
        String status
) {}
