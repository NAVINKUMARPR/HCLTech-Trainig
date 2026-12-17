package com.manuflow.model;

/**
 * Day 17: Sealed interface + pattern-matching switch for order lifecycle states.
 */
public sealed interface OrderStatus permits
        OrderStatus.Pending,
        OrderStatus.Planned,
        OrderStatus.InProgress,
        OrderStatus.Completed,
        OrderStatus.Dispatched,
        OrderStatus.Cancelled {

    record Pending() implements OrderStatus {}
    record Planned() implements OrderStatus {}
    record InProgress() implements OrderStatus {}
    record Completed() implements OrderStatus {}
    record Dispatched() implements OrderStatus {}
    record Cancelled() implements OrderStatus {}

    static OrderStatus fromCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Order status must not be blank");
        }
        return switch (code.strip().toUpperCase()) {
            case "PENDING" -> new Pending();
            case "PLANNED" -> new Planned();
            case "IN_PROGRESS" -> new InProgress();
            case "COMPLETED" -> new Completed();
            case "DISPATCHED" -> new Dispatched();
            case "CANCELLED" -> new Cancelled();
            default -> throw new IllegalArgumentException("Unknown order status: " + code);
        };
    }

    default String code() {
        return switch (this) {
            case Pending p -> "PENDING";
            case Planned p -> "PLANNED";
            case InProgress i -> "IN_PROGRESS";
            case Completed c -> "COMPLETED";
            case Dispatched d -> "DISPATCHED";
            case Cancelled x -> "CANCELLED";
        };
    }
}
