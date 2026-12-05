package com.hcl.priceaggregator;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Day 16: Compares Sequential, ExecutorService + Callable, and CompletableFuture.allOf
 * (including failure recovery with exceptionally) for aggregating slow supplier prices.
 */
public class PriceAggregatorApp {

    private static final SupplierClient CLIENT = new SupplierClient();

    public static void main(String[] args) throws Exception {
        System.out.println("=== Day 16: Price Aggregator ===");

        // 1. Sequential execution
        long seqStart = System.currentTimeMillis();
        List<SupplierQuote> seqQuotes = fetchSequentially();
        long seqTime = System.currentTimeMillis() - seqStart;
        printResult("1. Sequential", seqQuotes, seqTime);

        // 2. ExecutorService + Callable
        long execStart = System.currentTimeMillis();
        List<SupplierQuote> execQuotes = fetchWithExecutorService();
        long execTime = System.currentTimeMillis() - execStart;
        printResult("2. ExecutorService + Callable", execQuotes, execTime);

        // 3. CompletableFuture.allOf (all suppliers succeed)
        long cfStart = System.currentTimeMillis();
        List<SupplierQuote> cfQuotes = fetchWithCompletableFuture(false);
        long cfTime = System.currentTimeMillis() - cfStart;
        printResult("3. CompletableFuture.allOf", cfQuotes, cfTime);

        // 4. CompletableFuture.allOf with one supplier failing -> handled via exceptionally()
        long failStart = System.currentTimeMillis();
        List<SupplierQuote> fallbackQuotes = fetchWithCompletableFuture(true);
        long failTime = System.currentTimeMillis() - failStart;
        printResult("4. CompletableFuture + exceptionally (Supplier C fails)", fallbackQuotes, failTime);

        // 5. Timing comparison summary
        System.out.println("\n=== Timing Comparison ===");
        System.out.printf("Sequential                 : %d ms%n", seqTime);
        System.out.printf("ExecutorService + Callable : %d ms%n", execTime);
        System.out.printf("CompletableFuture.allOf    : %d ms%n", cfTime);
        System.out.printf("CompletableFuture + fallback: %d ms%n", failTime);
    }

    private static List<SupplierQuote> fetchSequentially() {
        return List.of(
                CLIENT.fetchPrice("Supplier A", 1200, 499.00, false),
                CLIENT.fetchPrice("Supplier B", 1800, 459.00, false),
                CLIENT.fetchPrice("Supplier C", 1400, 520.00, false)
        );
    }

    private static List<SupplierQuote> fetchWithExecutorService() throws Exception {
        List<Callable<SupplierQuote>> tasks = List.of(
                () -> CLIENT.fetchPrice("Supplier A", 1200, 499.00, false),
                () -> CLIENT.fetchPrice("Supplier B", 1800, 459.00, false),
                () -> CLIENT.fetchPrice("Supplier C", 1400, 520.00, false)
        );

        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Future<SupplierQuote>> futures = executor.invokeAll(tasks);
            return List.of(
                    futures.get(0).get(),
                    futures.get(1).get(),
                    futures.get(2).get()
            );
        }
    }

    private static List<SupplierQuote> fetchWithCompletableFuture(boolean failSupplierC) {
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            CompletableFuture<SupplierQuote> f1 = CompletableFuture
                    .supplyAsync(() -> CLIENT.fetchPrice("Supplier A", 1200, 499.00, false), pool);

            CompletableFuture<SupplierQuote> f2 = CompletableFuture
                    .supplyAsync(() -> CLIENT.fetchPrice("Supplier B", 1800, 459.00, false), pool);

            CompletableFuture<SupplierQuote> f3 = CompletableFuture
                    .supplyAsync(() -> CLIENT.fetchPrice("Supplier C", 1400, 520.00, failSupplierC), pool)
                    .exceptionally(ex -> {
                        System.out.println("  [Fallback] Recovered from error: " + ex.getCause().getMessage());
                        return SupplierQuote.unavailable("Supplier C");
                    });

            CompletableFuture.allOf(f1, f2, f3).join();
            return List.of(f1.join(), f2.join(), f3.join());
        }
    }

    private static void printResult(String label, List<SupplierQuote> quotes, long elapsedMs) {
        System.out.println("\n" + label + " (" + elapsedMs + " ms):");
        for (SupplierQuote q : quotes) {
            String status = q.available() ? String.format("Rs. %.2f", q.price()) : "UNAVAILABLE";
            System.out.printf("  - %-12s : %s%n", q.supplierName(), status);
        }
        quotes.stream()
                .filter(SupplierQuote::available)
                .min(Comparator.comparingDouble(SupplierQuote::price))
                .ifPresent(best -> System.out.printf("  Best Price -> %s (Rs. %.2f)%n",
                        best.supplierName(), best.price()));
    }
}
