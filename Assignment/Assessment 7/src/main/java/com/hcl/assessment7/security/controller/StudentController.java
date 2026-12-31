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
@RequestMapping("/api/student")
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
public class StudentController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "module", "Student Portal",
                "message", "Welcome to the protected student dashboard",
                "accessedBy", authentication.getName(),
                "requiredRoles", List.of("ROLE_STUDENT", "ROLE_ADMIN"),
                "activeCourses", List.of(
                        "Spring Core & Boot",
                        "RESTful Web Services",
                        "Spring Security & JWT"
                ),
                "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/grades")
    public ResponseEntity<Map<String, Object>> getGrades(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "accessedBy", authentication.getName(),
                "note", "Sample test data only",
                "grades", List.of(
                        Map.of("assessment", "Assessment 5 - SQL & Database", "score", 94, "status", "PASS"),
                        Map.of("assessment", "Assessment 6 - Spring Boot REST", "score", 92, "status", "PASS"),
                        Map.of("assessment", "Assessment 7 - Spring Security & JWT", "score", "PENDING", "status", "IN_REVIEW")
                ),
                "timestamp", Instant.now().toString()
        ));
    }
}
