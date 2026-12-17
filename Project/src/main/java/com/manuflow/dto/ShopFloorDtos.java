package com.manuflow.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ShopFloorDtos {

    private ShopFloorDtos() {}

    public record CreateAllocationRequest(
            @NotNull(message = "Production order ID is required")
            Long productionOrderId,
            @NotNull(message = "Machine ID is required")
            Long machineId,
            @NotNull(message = "Shift ID is required")
            Long shiftId,
            @NotNull(message = "Planned start is required")
            LocalDateTime plannedStart,
            @NotNull(message = "Planned end is required")
            LocalDateTime plannedEnd
    ) {}

    public record CreateProductionEntryRequest(
            @NotNull(message = "Production order ID is required")
            Long productionOrderId,
            @NotNull(message = "Machine ID is required")
            Long machineId,
            Long supervisorId,
            @NotNull(message = "Production date is required")
            LocalDate productionDate,
            @Min(value = 1, message = "Produced quantity must be at least 1")
            int producedQuantity,
            Integer approvedOverrunQuantity,
            LocalDateTime shiftClosedAt
    ) {}

    public record UnlockCorrectEntryRequest(
            @Min(value = 0, message = "Produced quantity cannot be negative")
            int producedQuantity,
            Integer approvedOverrunQuantity,
            Boolean keepLocked,
            @NotBlank(message = "Reason is required for audit")
            String reason
    ) {}

    public record CreateMaterialConsumptionRequest(
            @NotNull(message = "Production entry ID is required")
            Long productionEntryId,
            @NotNull(message = "Material ID is required")
            Long materialId,
            @NotNull(message = "Consumed quantity is required")
            @DecimalMin(value = "0.01", message = "Consumed quantity must be positive")
            BigDecimal consumedQuantity
    ) {}

    public record CreateInspectionRequest(
            @NotNull(message = "Production entry ID is required")
            Long productionEntryId,
            Long inspectorId,
            @Min(value = 1, message = "Inspected quantity must be at least 1")
            int inspectedQuantity,
            @Min(value = 0, message = "Accepted quantity cannot be negative")
            int acceptedQuantity,
            @Min(value = 0, message = "Rejected quantity cannot be negative")
            int rejectedQuantity,
            String rejectionReason
    ) {}
}
