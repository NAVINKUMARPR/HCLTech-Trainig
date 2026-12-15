package com.manuflow.auth.controller;

import com.manuflow.auth.dto.LoginRequest;
import com.manuflow.auth.dto.LoginResponse;
import com.manuflow.auth.security.JwtService;
import com.manuflow.auth.user.AppUser;
import com.manuflow.auth.user.AppUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AppUserRepository users;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(AppUserRepository users, JwtService jwtService) {
        this.users = users;
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public LoginResponse.UserDto me(Authentication authentication) {
        AppUser user = users.findByUsername(authentication.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session is invalid"));
        return new LoginResponse.UserDto(user.getId(), user.getFullName(), user.getUsername(), user.getRole());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AppUser user = users.findByUsername(request.username())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        String token = jwtService.generateToken(user);
        return new LoginResponse(token, new LoginResponse.UserDto(
            user.getId(), user.getFullName(), user.getUsername(), user.getRole()
        ));
    }
}
