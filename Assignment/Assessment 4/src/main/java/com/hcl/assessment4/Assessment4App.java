package com.hcl.assessment4;

import java.util.List;

/**
 * Main entry point demonstrating invoice calculation and Apache Commons Lang3 normalization.
 */
public class Assessment4App {

    public static void main(String[] args) {
        List<OrderItem> items = List.of(
                new OrderItem("  sku-101 ", "  Mechanical   Keyboard ", 1500.00, 1),
                new OrderItem("sku-102", "Wireless Mouse", 500.00, 2)
        );

        InvoiceCalculator calculator = new InvoiceCalculator();
        double subtotal = calculator.calculateSubtotal(items);
        String coupon = "  save10  ";
        int discountPct = calculator.resolveDiscountPercent(coupon);
        double netTotal = calculator.calculateTotalAfterDiscount(items, coupon);

        System.out.println("=== Order Invoice Summary ===");
        for (OrderItem item : items) {
            System.out.printf("%-8s | %-22s | Qty: %d | Line Total: %.2f%n",
                    item.sku(), item.name(), item.quantity(), item.lineTotal());
        }
        System.out.printf("Subtotal          : %.2f%n", subtotal);
        System.out.printf("Coupon (%s)   : %d%%%n", coupon.trim().toUpperCase(), discountPct);
        System.out.printf("Payable Total     : %.2f%n", netTotal);
    }
}
