package com.hcl.subscription;

import java.time.LocalDate;

/**
 * Represents a customer subscription plan with start date, duration, and grace period.
 */
public record Subscription(
        String id,
        String customerName,
        String planName,
        LocalDate startDate,
        int durationDays,
        int graceDays
) {
    public enum Status {
        ACTIVE,
        IN_GRACE_PERIOD,
        EXPIRED
    }
}
