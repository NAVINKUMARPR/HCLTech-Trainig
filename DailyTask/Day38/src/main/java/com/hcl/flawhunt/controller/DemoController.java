package com.hcl.flawhunt.controller;

import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DemoController {

    @GetMapping("/public/health")
    public Map<String, String> publicHealth() {
        return Map.of("status", "UP");
    }

    @GetMapping("/books")
    public Map<String, String> listBooks() {
        return Map.of("books", "ok");
    }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> deleteBook(@PathVariable Long id) {
        return Map.of("deleted", String.valueOf(id));
    }

    @GetMapping("/admin/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminMetrics() {
        return Map.of("role", "ADMIN");
    }

    @GetMapping("/internal/debug")
    public Map<String, String> unlistedEndpoint() {
        return Map.of("secret", "protected-by-deny-by-default");
    }
}
