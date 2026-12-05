package com.hcl.priceaggregator;

/**
 * Simulates slow external supplier API calls (1-2 seconds latency).
 */
public class SupplierClient {

    public SupplierQuote fetchPrice(String supplierName, long delayMillis, double price, boolean shouldFail) {
        sleepMillis(delayMillis);
        if (shouldFail) {
            throw new RuntimeException(supplierName + " timed out while fetching price.");
        }
        return new SupplierQuote(supplierName, price, true);
    }

    private void sleepMillis(long delayMillis) {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for supplier response", e);
        }
    }
}
