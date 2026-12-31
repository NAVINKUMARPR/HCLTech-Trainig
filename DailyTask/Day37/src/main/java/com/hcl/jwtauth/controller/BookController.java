package com.hcl.jwtauth.controller;

import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @GetMapping
    public Map<String, Object> listBooks(Authentication authentication) {
        return Map.of(
                "authenticatedUser", authentication.getName(),
                "books", List.of(
                        Map.of("id", 1, "title", "Core Java Handbook"),
                        Map.of("id", 2, "title", "JWT Security Guide")));
    }
}
