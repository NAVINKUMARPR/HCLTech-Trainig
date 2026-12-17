package com.manuflow.model;

import java.time.LocalDateTime;

public record User(
        Long userId,
        String fullName,
        String username,
        String password,
        String role,
        boolean active,
        LocalDateTime createdAt
) {}
