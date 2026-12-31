package com.hcl.assessment9.monitoring.service;

import com.hcl.assessment9.monitoring.dto.RegisterAccountRequest;
import com.hcl.assessment9.monitoring.dto.TokenRequest;
import com.hcl.assessment9.monitoring.exception.DuplicateResourceException;
import com.hcl.assessment9.monitoring.exception.InvalidCredentialsException;
import com.hcl.assessment9.monitoring.logging.LogSanitizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final String TEST_USER = "demo-user";
    private static final String TEST_PASS = "DemoPass@123!";

    private final Set<String> registeredUsernames = ConcurrentHashMap.newKeySet();

    public Map<String, Object> registerAccount(RegisterAccountRequest request) {
        String safeUsername = LogSanitizer.sanitize(request.username());
        String maskedEmail = LogSanitizer.maskEmail(request.email());
        String maskedPhone = LogSanitizer.maskPhone(request.phone());

        log.debug("Processing account registration username={} email={} phone={}",
                safeUsername, maskedEmail, maskedPhone);

        if (!registeredUsernames.add(safeUsername.toLowerCase())) {
            log.warn("Account registration rejected due to duplicate username={}", safeUsername);
            throw new DuplicateResourceException("Username is already registered");
        }

        // Password is NEVER logged (even at DEBUG level)
        log.info("Account registered successfully username={} email={} phone={}",
                safeUsername, maskedEmail, maskedPhone);

        return Map.of(
                "username", request.username(),
                "emailMasked", maskedEmail,
                "status", "REGISTERED",
                "timestamp", Instant.now().toString()
        );
    }

    public Map<String, Object> issueTestToken(TokenRequest request) {
        String safeUsername = LogSanitizer.sanitize(request.username());

        // Test-only credential check for logging demonstration
        if (!TEST_USER.equals(request.username()) || !TEST_PASS.equals(request.password())) {
            log.warn("Token request failed invalid credentials for username={}", safeUsername);
            throw new InvalidCredentialsException("Invalid username or password");
        }

        String testToken = "test-tok-" + UUID.randomUUID();
        long expiresInSeconds = 900L;

        // Raw token and password are NEVER logged
        log.info("Issued access token username={} token={} expiresInSeconds={}",
                safeUsername, LogSanitizer.redactToken(testToken), expiresInSeconds);

        return Map.of(
                "tokenType", "Bearer",
                "accessToken", testToken,
                "expiresInSeconds", expiresInSeconds,
                "username", request.username(),
                "timestamp", Instant.now().toString()
        );
    }
}
