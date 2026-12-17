package com.manuflow.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class OrderDtos {

    private OrderDtos() {}

    public record CreateCustomerOrderRequest(
            @NotBlank(message = "Customer reference is required")
            String customerReference,
            @NotNull(message = "Product ID is required")
            Long productId,
            @Min(value = 1, message = "Ordered quantity must be at least 1")
            int orderedQuantity,
            @NotNull(message = "Order date is required")
            LocalDate orderDate,
            @NotNull(message = "Due date is required")
            LocalDate dueDate
    ) {}

    public record CustomerOrderResponse(
            Long customerOrderId,
            String customerReference,
            Long productId,
            String productCode,
            String productName,
            int orderedQuantity,
            int plannedQuantity,
            int producedQuantity,
            int acceptedQuantity,
            int rejectedQuantity,
            int dispatchedQuantity,
            int availableForDispatch,
            double completionPercent,
            String rejectRateDisplay,
            LocalDate orderDate,
            LocalDate dueDate,
            String status
    ) {}

    public record CreateProductionOrderRequest(
            @NotNull(message = "Customer order ID is required")
            Long customerOrderId,
            @Min(value = 1, message = "Planned quantity must be at least 1")
            int plannedQuantity,
            Integer approvedOverrunQuantity,
            Integer priority,
            @NotNull(message = "Planned start date is required")
            LocalDate plannedStart,
            @NotNull(message = "Planned end date is required")
            LocalDate plannedEnd
    ) {}

    public record ProductionOrderResponse(
            Long productionOrderId,
            Long customerOrderId,
            Long productId,
            int plannedQuantity,
            int approvedOverrunQuantity,
            int priority,
            LocalDate plannedStart,
            LocalDate plannedEnd,
            String status,
            int producedQuantity,
            int acceptedQuantity,
            int rejectedQuantity,
            double attainmentPercent
    ) {}

    public record ScheduledOrderItem(
            int sequence,
            Long productionOrderId,
            Long customerOrderId,
            int priority,
            int plannedQuantity,
            LocalDate plannedEnd,
            String status,
            String policyUsed
    ) {}
}
