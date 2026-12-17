package com.manuflow.model;

public record Material(
        Long materialId,
        String materialCode,
        String materialName,
        String unitOfMeasure
) {}
