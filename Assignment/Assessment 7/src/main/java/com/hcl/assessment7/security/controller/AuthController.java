package com.hcl.assessment7.security.controller;

import com.hcl.assessment7.security.dto.LoginRequest;
import com.hcl.assessment7.security.dto.LoginResponse;
import com.hcl.assessment7.security.security.JwtService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        JwtService.GeneratedToken generated = jwtService.generateToken(userDetails);

        log.info("Issued JWT access token for user={} roles={}", userDetails.getUsername(), generated.roles());

        LoginResponse response = new LoginResponse(
                "Bearer",
                generated.token(),
                generated.issuedAt(),
                generated.expiresAt(),
                jwtService.getExpirationSeconds(),
                userDetails.getUsername(),
                generated.roles()
        );
        return ResponseEntity.ok(response);
    }
}
