package com.manuflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            String fullName,
            @NotBlank(message = "Username is required")
            String username,
            @NotBlank(message = "Password is required")
            @Size(min = 4, message = "Password must be at least 4 characters")
            String password,
            String role
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Username is required")
            String username,
            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record UserResponse(
            Long userId,
            String fullName,
            String username,
            String role,
            boolean active
    ) {}

    public record LoginResponse(
            String message,
            UserResponse user
    ) {}
}
