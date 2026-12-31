package com.hcl.assessment9.monitoring.dto;

import jakarta.validation.constraints.NotBlank;

public record TokenRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password
) {
    @Override
    public String toString() {
        return "TokenRequest[username=" + username + ", password=[REDACTED]]";
    }
}
