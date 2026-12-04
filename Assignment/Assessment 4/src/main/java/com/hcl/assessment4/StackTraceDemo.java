package com.hcl.assessment4;

import java.util.ArrayList;
import java.util.List;

/**
 * Reproduces a realistic multi-frame stack trace on malformed CSV order data
 * for Requirement 5 (stack trace inspection).
 */
public class StackTraceDemo {

    public static void main(String[] args) {
        List<String> rawBatch = List.of(
                "sku-101,Mechanical Keyboard,2500.00,1",
                "sku-102,Wireless Mouse"
        );
        loadOrderBatch(rawBatch);
    }

    public static List<OrderItem> loadOrderBatch(List<String> lines) {
        List<OrderItem> items = new ArrayList<>();
        for (String line : lines) {
            items.add(parseOrderLine(line));
        }
        return items;
    }

    public static OrderItem parseOrderLine(String rawLine) {
        String[] parts = rawLine.split(",");
        String sku = parts[0];
        String name = parts[1];
        double price = Double.parseDouble(parts[2]);
        int qty = Integer.parseInt(parts[3]);
        return new OrderItem(sku, name, price, qty);
    }
}
