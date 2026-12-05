package com.hcl.priceaggregator;

/**
 * Represents a price quote returned by a supplier (or a fallback on failure).
 */
public record SupplierQuote(String supplierName, double price, boolean available) {

    public static SupplierQuote unavailable(String supplierName) {
        return new SupplierQuote(supplierName, Double.MAX_VALUE, false);
    }
}
