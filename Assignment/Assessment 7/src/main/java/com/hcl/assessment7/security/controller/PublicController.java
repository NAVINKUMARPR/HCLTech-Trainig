package com.hcl.assessment7.security.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getPublicInfo() {
        return ResponseEntity.ok(Map.of(
                "service", "Assessment 7 - Spring Security & JWT Demo API",
                "status", "UP",
                "access", "PUBLIC",
                "authenticationRequired", false,
                "timestamp", Instant.now().toString(),
                "availableEndpoints", List.of(
                        "GET  /api/public/info        (PUBLIC)",
                        "POST /api/auth/login         (PUBLIC - obtain JWT)",
                        "GET  /api/common/profile     (AUTHENTICATED: STUDENT or ADMIN)",
                        "GET  /api/student/dashboard  (ROLE: STUDENT or ADMIN)",
                        "GET  /api/student/grades     (ROLE: STUDENT or ADMIN)",
                        "GET  /api/admin/dashboard    (ROLE: ADMIN only)",
                        "GET  /api/admin/users        (ROLE: ADMIN only)"
                )
        ));
    }
}
