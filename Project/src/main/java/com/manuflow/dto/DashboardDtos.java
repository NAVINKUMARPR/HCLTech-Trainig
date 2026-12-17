package com.manuflow.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class DashboardDtos {

    private DashboardDtos() {}

    public record CreateDispatchRequest(
            @NotNull(message = "Customer order ID is required")
            Long customerOrderId,
            Long createdBy,
            @Min(value = 1, message = "Dispatched quantity must be at least 1")
            int dispatchedQuantity,
            LocalDate dispatchDate,
            String carrierReference
    ) {}

    public record DispatchResponse(
            Long dispatchId,
            Long customerOrderId,
            String deliveryNoteNumber,
            LocalDate dispatchDate,
            int dispatchedQuantity,
            String carrierReference,
            String deliveryNoteText
    ) {}

    public record MachineOeeSummary(
            Long machineId,
            String machineCode,
            String machineName,
            int totalProduced,
            int totalAccepted,
            int totalRejected,
            double availabilityPercent,
            double performancePercent,
            double qualityPercent,
            double oeePercent
    ) {}

    public record OeeDashboardResponse(
            LocalDate from,
            LocalDate to,
            int totalOrders,
            int completedOrders,
            int openOrders,
            double averageOrderQuantity,
            double attainmentPercent,
            String rejectRateDisplay,
            double averageOeePercent,
            Map<String, Long> ordersByStatus,
            List<MachineOeeSummary> machines
    ) {}
}
