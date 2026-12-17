package com.manuflow.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Dispatch(
        Long dispatchId,
        Long customerOrderId,
        Long createdBy,
        String deliveryNoteNumber,
        LocalDate dispatchDate,
        int dispatchedQuantity,
        String carrierReference,
        LocalDateTime createdAt
) {}
