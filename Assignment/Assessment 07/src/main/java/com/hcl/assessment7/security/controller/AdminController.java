package com.hcl.assessment7.security.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getAdminDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "module", "Administration Console",
                "message", "Welcome to the ADMIN-only dashboard",
                "accessedBy", authentication.getName(),
                "requiredRole", "ROLE_ADMIN",
                "summary", Map.of(
                        "totalTestUsers", 2,
                        "activeRoles", List.of("ROLE_ADMIN", "ROLE_STUDENT"),
                        "sessionPolicy", "STATELESS",
                        "signingAlgorithm", "HS256",
                        "accessTokenTtlSeconds", 900
                ),
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, Object>> listUsersSummary(Authentication authentication) {
        // Never return passwords or password hashes
        return ResponseEntity.ok(Map.of(
                "accessedBy", authentication.getName(),
                "note", "Test accounts summary only (credentials excluded)",
                "users", List.of(
                        Map.of("username", "student", "roles", List.of("ROLE_STUDENT"), "enabled", true),
                        Map.of("username", "admin", "roles", List.of("ROLE_ADMIN"), "enabled", true)
                ),
                "timestamp", Instant.now().toString()
        ));
    }
}
