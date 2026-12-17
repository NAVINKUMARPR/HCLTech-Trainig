package com.manuflow.model;

import java.time.LocalTime;

public record Shift(
        Long shiftId,
        String shiftName,
        LocalTime startTime,
        LocalTime endTime
) {}
