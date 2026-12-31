package com.hcl.assessment4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceCalculatorTest {

    private final InvoiceCalculator calculator = new InvoiceCalculator();

    @Test
    void normalizesSkuAndItemNameUsingCommonsLang() {
        OrderItem item = new OrderItem("  sku-901 ", "  USB-C   Hub ", 750.0, 2);
        assertEquals("SKU-901", item.sku());
        assertEquals("USB-C Hub", item.name());
        assertEquals(1500.0, item.lineTotal(), 0.001);
    }

    @Test
    void appliesTenPercentDiscountForSave10Coupon() {
        List<OrderItem> items = List.of(new OrderItem("SKU-1", "Monitor", 1000.0, 1));
        double total = calculator.calculateTotalAfterDiscount(items, "  save10 ");
        assertEquals(900.0, total, 0.001);
    }

    @Test
    void appliesTwentyPercentDiscountForSave20Coupon() {
        List<OrderItem> items = List.of(
                new OrderItem("SKU-1", "Keyboard", 1500.0, 1),
                new OrderItem("SKU-2", "Mouse", 500.0, 1)
        );
        double total = calculator.calculateTotalAfterDiscount(items, "SAVE20");
        assertEquals(1600.0, total, 0.001);
    }

    @Test
    void ignoresUnknownCouponCode() {
        List<OrderItem> items = List.of(new OrderItem("SKU-1", "Cable", 250.0, 2));
        double total = calculator.calculateTotalAfterDiscount(items, "INVALID");
        assertEquals(500.0, total, 0.001);
    }

    @Test
    void rejectsInvalidOrderItemArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> new OrderItem("   ", "Item", 100.0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new OrderItem("SKU-1", "Item", -10.0, 1));
    }
}
