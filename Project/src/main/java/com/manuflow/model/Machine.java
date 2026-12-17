package com.manuflow.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Machine(
        Long machineId,
        String machineCode,
        String machineName,
        String status,
        BigDecimal ratedCapacity,
        LocalDateTime createdAt
) {}
