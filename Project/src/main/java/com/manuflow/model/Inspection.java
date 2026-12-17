package com.manuflow.model;

import java.time.LocalDateTime;

public record Inspection(
        Long inspectionId,
        Long productionEntryId,
        Long inspectorId,
        int inspectedQuantity,
        int acceptedQuantity,
        int rejectedQuantity,
        String rejectionReason,
        LocalDateTime inspectedAt
) {}
