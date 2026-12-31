package com.hcl.jwtauth.controller;

import com.hcl.jwtauth.dto.AuthDtos.LoginRequest;
import com.hcl.jwtauth.dto.AuthDtos.LogoutRequest;
import com.hcl.jwtauth.dto.AuthDtos.RefreshRequest;
import com.hcl.jwtauth.dto.AuthDtos.TokenResponse;
import com.hcl.jwtauth.security.JwtService;
import com.hcl.jwtauth.security.TokenStore;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final TokenStore tokenStore;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserDetailsService userDetailsService,
            JwtService jwtService,
            TokenStore tokenStore) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.tokenStore = tokenStore;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            UserDetails user = (UserDetails) auth.getPrincipal();

            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            Claims refreshClaims = jwtService.parseAndValidate(refreshToken);
            tokenStore.saveRefreshToken(refreshClaims.getId(), user.getUsername());

            return ResponseEntity.ok(new TokenResponse(
                    "Bearer",
                    accessToken,
                    jwtService.getAccessExpirationSeconds(),
                    refreshToken));
        } catch (BadCredentialsException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            Claims claims = jwtService.parseAndValidate(request.refreshToken());
            String type = claims.get("type", String.class);
            String jti = claims.getId();

            if (!"refresh".equals(type) || !tokenStore.isRefreshTokenActive(jti)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or revoked");
            }

            UserDetails user = userDetailsService.loadUserByUsername(claims.getSubject());
            String newAccessToken = jwtService.generateAccessToken(user);

            return ResponseEntity.ok(new TokenResponse(
                    "Bearer",
                    newAccessToken,
                    jwtService.getAccessExpirationSeconds(),
                    request.refreshToken()));
        } catch (JwtException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired or tampered");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @RequestBody(required = false) LogoutRequest body,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (body != null && body.refreshToken() != null && !body.refreshToken().isBlank()) {
            try {
                Claims refreshClaims = jwtService.parseAndValidate(body.refreshToken());
                tokenStore.revokeRefreshToken(refreshClaims.getId());
            } catch (JwtException ignored) {
                // Already expired or invalid
            }
        }

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                Claims accessClaims = jwtService.parseAndValidate(authHeader.substring(7));
                tokenStore.revokeAccessToken(accessClaims.getId());
            } catch (JwtException ignored) {
                // Already expired or invalid
            }
        }

        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }
}
