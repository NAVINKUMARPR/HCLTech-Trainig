package com.manuflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record ProductionEntry(
        Long productionEntryId,
        Long productionOrderId,
        Long machineId,
        Long shiftId,
        Long supervisorId,
        LocalDate productionDate,
        int producedQuantity,
        int approvedOverrunQuantity,
        boolean locked,
        LocalDateTime shiftClosedAt,
        LocalDateTime createdAt
) {
    /**
     * Day 15 java.time: checks whether 24-hour shift lock has expired.
     */
    public boolean isEffectivelyLocked(LocalDateTime now, int lockHours) {
        if (locked) {
            return true;
        }
        return shiftClosedAt != null && ChronoUnit.HOURS.between(shiftClosedAt, now) >= lockHours;
    }
}
