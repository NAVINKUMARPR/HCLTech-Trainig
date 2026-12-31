package com.hcl.assessment9.monitoring.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterAccountRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        String phone,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password
) {
    @Override
    public String toString() {
        // Safe toString() prevents accidental password/PII leakage if DTO is ever passed to a logger
        return "RegisterAccountRequest[username=" + username + ", email=[MASKED], phone=[MASKED], password=[REDACTED]]";
    }
}
