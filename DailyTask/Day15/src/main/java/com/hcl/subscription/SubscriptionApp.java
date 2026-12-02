package com.hcl.subscription;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * Demo runner for Day 15: Subscription Calculator (java.time) + Optional lookup service.
 */
public class SubscriptionApp {

    public static void main(String[] args) {
        LocalDate todayIst = LocalDate.now(SubscriptionCalculator.IST_ZONE);

        SubscriptionService service = new SubscriptionService();
        service.save(new Subscription("SUB-101", "Aarav", "Pro Annual", todayIst.minusDays(20), 30, 5));
        service.save(new Subscription("SUB-102", "Meera", "Starter Monthly", todayIst.minusDays(33), 30, 5));
        service.save(new Subscription("SUB-103", "Rohan", "Team Monthly", todayIst.minusDays(45), 30, 5));

        System.out.println("=== Subscription Calculator (Today IST: " + todayIst + ") ===\n");

        for (String id : List.of("SUB-101", "SUB-102", "SUB-103")) {
            Subscription sub = service.getByIdOrThrow(id);
            printSummary(sub, todayIst);
        }

        // Demonstrate IST <-> UTC conversion
        ZonedDateTime nowUtc = ZonedDateTime.now(SubscriptionCalculator.UTC_ZONE);
        ZonedDateTime nowIst = SubscriptionCalculator.utcToIst(nowUtc);
        System.out.println("=== Time Zone Conversion Demo ===");
        System.out.println("Current UTC : " + nowUtc.format(SubscriptionCalculator.DISPLAY_FORMAT));
        System.out.println("Current IST : " + nowIst.format(SubscriptionCalculator.DISPLAY_FORMAT));
        System.out.println("IST -> UTC  : " + SubscriptionCalculator.istToUtc(nowIst.toLocalDateTime())
                .format(SubscriptionCalculator.DISPLAY_FORMAT));

        // Demonstrate Optional fallback and custom exception via orElseThrow
        System.out.println("\n=== Optional & Custom Exception Demo ===");
        System.out.println("Fallback plan for SUB-999: " + service.getPlanNameOrDefault("SUB-999", "Free Tier"));

        try {
            service.getByIdOrThrow("SUB-999");
        } catch (SubscriptionNotFoundException ex) {
            System.out.println("Caught expected exception: " + ex.getMessage());
        }
    }

    private static void printSummary(Subscription sub, LocalDate today) {
        LocalDate expiryDate = SubscriptionCalculator.calculateExpiryDate(sub);
        LocalDate graceEndDate = SubscriptionCalculator.calculateGraceEndDate(sub);
        long daysLeft = SubscriptionCalculator.daysRemaining(sub, today);
        Subscription.Status status = SubscriptionCalculator.getStatus(sub, today);

        ZonedDateTime expiryIst = SubscriptionCalculator.expiryAtEndOfDayIst(sub);
        ZonedDateTime expiryUtc = SubscriptionCalculator.istToUtc(expiryIst.toLocalDateTime());

        System.out.println("ID             : " + sub.id() + " (" + sub.customerName() + " - " + sub.planName() + ")");
        System.out.println("Start Date     : " + sub.startDate());
        System.out.println("Expiry Date    : " + expiryDate + " (Days remaining: " + daysLeft + ")");
        System.out.println("Grace End Date : " + graceEndDate + " (Grace: " + sub.graceDays() + " days)");
        System.out.println("Status         : " + status);
        System.out.println("Expiry (IST)   : " + expiryIst.format(SubscriptionCalculator.DISPLAY_FORMAT));
        System.out.println("Expiry (UTC)   : " + expiryUtc.format(SubscriptionCalculator.DISPLAY_FORMAT));
        System.out.println();
    }
}
