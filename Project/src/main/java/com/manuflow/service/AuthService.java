package com.manuflow.service;

import com.manuflow.dto.AuthDtos.LoginRequest;
import com.manuflow.dto.AuthDtos.LoginResponse;
import com.manuflow.dto.AuthDtos.RegisterRequest;
import com.manuflow.dto.AuthDtos.UserResponse;
import com.manuflow.exception.DuplicateResourceException;
import com.manuflow.exception.InvalidCredentialsException;
import com.manuflow.exception.ResourceNotFoundException;
import com.manuflow.model.User;
import com.manuflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * Simple authentication and user management service (without Spring Security/JWT).
 */
@Service
public class AuthService {

    private static final Set<String> VALID_ROLES = Set.of(
            "ADMIN", "PRODUCTION_PLANNER", "SUPERVISOR", "QUALITY_INSPECTOR"
    );

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse register(RegisterRequest request) {
        String username = request.username().strip().toLowerCase();
        if (userRepository.findByUsernameIgnoreCase(username).isPresent()) {
            throw new DuplicateResourceException("Username already exists: " + username);
        }

        String role = (request.role() == null || request.role().isBlank())
                ? "SUPERVISOR"
                : request.role().strip().toUpperCase();

        if (!VALID_ROLES.contains(role)) {
            throw new IllegalArgumentException("Invalid role: " + role + ". Allowed: " + VALID_ROLES);
        }

        User saved = userRepository.insert(request.fullName().strip(), username, request.password(), role);
        return toResponse(saved);
    }

    public LoginResponse login(LoginRequest request) {
        String username = request.username().strip().toLowerCase();
        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!user.active()) {
            throw new InvalidCredentialsException("User account is inactive");
        }
        if (!user.password().equals(request.password())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return new LoginResponse("Login successful", toResponse(user));
    }

    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return toResponse(user);
    }

    public UserResponse updateUserStatus(Long id, boolean active) {
        getUserById(id);
        userRepository.updateActive(id, active);
        return getUserById(id);
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.userId(), u.fullName(), u.username(), u.role(), u.active());
    }
}
