package com.hcl.assessment4;

import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

/**
 * Calculates order subtotals, coupon discounts, and net invoice totals.
 */
public class InvoiceCalculator {

    /**
     * Computes raw subtotal before any coupon discount.
     */
    public double calculateSubtotal(List<OrderItem> items) {
        Validate.notNull(items, "Order items list must not be null.");
        double subtotal = 0.0;
        for (OrderItem item : items) {
            Validate.notNull(item, "Order item must not be null.");
            subtotal += item.lineTotal();
        }
        return subtotal;
    }

    /**
     * Resolves integer discount percentage for a normalized coupon code.
     */
    public int resolveDiscountPercent(String couponCode) {
        String normalized = StringUtils.upperCase(StringUtils.trimToEmpty(couponCode));
        return switch (normalized) {
            case "SAVE10" -> 10;
            case "SAVE20" -> 20;
            default -> 0;
        };
    }

    /**
     * Computes the final payable amount after applying a coupon discount.
     */
    public double calculateTotalAfterDiscount(List<OrderItem> items, String couponCode) {
        double subtotal = calculateSubtotal(items);
        int discountPercent = resolveDiscountPercent(couponCode);
        // Fix: use floating-point division (100.0) instead of integer division (100)
        double discountAmount = subtotal * (discountPercent / 100.0);
        return subtotal - discountAmount;
    }
}
