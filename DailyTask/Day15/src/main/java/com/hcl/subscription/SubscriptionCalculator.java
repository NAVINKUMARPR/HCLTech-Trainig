package com.hcl.subscription;

import com.hcl.subscription.Subscription.Status;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Performs subscription date calculations and IST/UTC conversions using java.time.
 */
public final class SubscriptionCalculator {

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    public static final ZoneId UTC_ZONE = ZoneId.of("UTC");
    public static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");

    private SubscriptionCalculator() {
    }

    /** Computes the subscription expiry date from startDate + durationDays. */
    public static LocalDate calculateExpiryDate(Subscription sub) {
        return sub.startDate().plusDays(sub.durationDays());
    }

    /** Computes the last valid date including the grace period. */
    public static LocalDate calculateGraceEndDate(Subscription sub) {
        return calculateExpiryDate(sub).plusDays(sub.graceDays());
    }

    /** Computes days remaining until expiry (negative when past expiry). */
    public static long daysRemaining(Subscription sub, LocalDate today) {
        return ChronoUnit.DAYS.between(today, calculateExpiryDate(sub));
    }

    /** Determines whether the subscription is ACTIVE, IN_GRACE_PERIOD, or EXPIRED. */
    public static Status getStatus(Subscription sub, LocalDate today) {
        LocalDate expiry = calculateExpiryDate(sub);
        if (!today.isAfter(expiry)) {
            return Status.ACTIVE;
        }
        LocalDate graceEnd = calculateGraceEndDate(sub);
        return !today.isAfter(graceEnd) ? Status.IN_GRACE_PERIOD : Status.EXPIRED;
    }

    /** Converts an IST LocalDateTime to the equivalent UTC ZonedDateTime. */
    public static ZonedDateTime istToUtc(LocalDateTime istDateTime) {
        return ZonedDateTime.of(istDateTime, IST_ZONE).withZoneSameInstant(UTC_ZONE);
    }

    /** Converts a UTC ZonedDateTime to the equivalent IST ZonedDateTime. */
    public static ZonedDateTime utcToIst(ZonedDateTime utcDateTime) {
        return utcDateTime.withZoneSameInstant(IST_ZONE);
    }

    /** Returns the end-of-day expiry timestamp in IST. */
    public static ZonedDateTime expiryAtEndOfDayIst(Subscription sub) {
        return ZonedDateTime.of(calculateExpiryDate(sub), LocalTime.of(23, 59, 59), IST_ZONE);
    }
}
