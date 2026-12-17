package com.manuflow.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalTime;

public final class MasterDataDtos {

    private MasterDataDtos() {}

    public record ProductRequest(
            @NotBlank(message = "Product code is required")
            String productCode,
            @NotBlank(message = "Product name is required")
            String productName,
            @NotBlank(message = "Unit of measure is required")
            String unitOfMeasure,
            Boolean active
    ) {}

    public record MachineRequest(
            @NotBlank(message = "Machine code is required")
            String machineCode,
            @NotBlank(message = "Machine name is required")
            String machineName,
            String status,
            @NotNull(message = "Rated capacity is required")
            @DecimalMin(value = "0.01", message = "Rated capacity must be positive")
            BigDecimal ratedCapacity
    ) {}

    public record ShiftRequest(
            @NotBlank(message = "Shift name is required")
            String shiftName,
            @NotNull(message = "Start time is required")
            LocalTime startTime,
            @NotNull(message = "End time is required")
            LocalTime endTime
    ) {}

    public record MaterialRequest(
            @NotBlank(message = "Material code is required")
            String materialCode,
            @NotBlank(message = "Material name is required")
            String materialName,
            @NotBlank(message = "Unit of measure is required")
            String unitOfMeasure
    ) {}
}
