package com.hcl.analytics;

/**
 * Represents a single sales order.
 */
public record Order(
        int id,
        String customer,
        String category,
        String product,
        int quantity,
        double unitPrice,
        Status status
) {
    public enum Status {
        COMPLETED,
        PENDING
    }

    public double totalAmount() {
        return quantity * unitPrice;
    }

    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }
}
