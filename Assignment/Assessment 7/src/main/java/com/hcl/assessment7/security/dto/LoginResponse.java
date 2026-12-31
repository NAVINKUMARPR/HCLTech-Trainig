package com.hcl.assessment7.security.dto;

import java.time.Instant;
import java.util.List;

public record LoginResponse(
        String tokenType,
        String accessToken,
        Instant issuedAt,
        Instant expiresAt,
        long expiresInSeconds,
        String username,
        List<String> roles
) {
}
