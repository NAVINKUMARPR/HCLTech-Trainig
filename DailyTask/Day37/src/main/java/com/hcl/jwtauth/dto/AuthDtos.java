package com.hcl.jwtauth.dto;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "username is required") String username,
            @NotBlank(message = "password is required") String password) {
    }

    public record RefreshRequest(
            @NotBlank(message = "refreshToken is required") String refreshToken) {
    }

    public record LogoutRequest(String refreshToken) {
    }

    public record TokenResponse(
            String tokenType,
            String accessToken,
            long expiresInSeconds,
            String refreshToken) {
    }
}
