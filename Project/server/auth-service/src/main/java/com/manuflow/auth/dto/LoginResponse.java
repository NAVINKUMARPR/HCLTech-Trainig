package com.manuflow.auth.dto;

public record LoginResponse(String accessToken, UserDto user) {
    public record UserDto(Long id, String fullName, String username, String role) {}
}
