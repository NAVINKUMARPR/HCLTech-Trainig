package com.hcl.assessment7.security.security;

import com.hcl.assessment7.security.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "VGVzdE9ubHlKd3RTaWduaW5nS2V5LURvTm90VXNlSW5Qcm9kdWN0aW9uLUFzc2Vzc21lbnQ3LTIwMjYh";
    private static final String TEST_ISSUER = "hcl-assessment7-api";

    private JwtService jwtService;
    private UserDetails studentUser;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties(TEST_SECRET, TEST_ISSUER, 900_000L, 0L);
        jwtService = new JwtService(properties);
        studentUser = User.builder()
                .username("student")
                .password("unused-in-token-test")
                .roles("STUDENT")
                .build();
    }

    @Test
    void shouldGenerateAndValidateJwtWithExpectedClaims() {
        JwtService.GeneratedToken generated = jwtService.generateToken(studentUser);
        Claims claims = jwtService.parseAndValidateClaims(generated.token());

        assertThat(claims.getSubject()).isEqualTo("student");
        assertThat(claims.getIssuer()).isEqualTo(TEST_ISSUER);
        assertThat(claims.getId()).isNotBlank();
        assertThat(claims.get("roles", List.class)).containsExactly("ROLE_STUDENT");
        assertThat(claims.getExpiration()).isAfter(claims.getIssuedAt());
    }

    @Test
    void shouldRejectTamperedPayloadToken() {
        String validToken = jwtService.generateToken(studentUser).token();
        String[] parts = validToken.split("\\.");

        // Tamper payload to claim ROLE_ADMIN without re-signing
        String fakePayloadJson = "{\"sub\":\"student\",\"roles\":[\"ROLE_ADMIN\"],\"iss\":\"" + TEST_ISSUER + "\"}";
        String fakePayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(fakePayloadJson.getBytes(StandardCharsets.UTF_8));
        String tamperedToken = parts[0] + "." + fakePayload + "." + parts[2];

        assertThatThrownBy(() -> jwtService.parseAndValidateClaims(tamperedToken))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void shouldRejectExpiredToken() {
        Instant pastIssued = Instant.now().minusSeconds(120);
        Instant pastExpiry = Instant.now().minusSeconds(60);
        String expiredToken = jwtService.generateToken(studentUser, pastIssued, pastExpiry).token();

        assertThatThrownBy(() -> jwtService.parseAndValidateClaims(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void shouldRejectUnsignedAlgNoneToken() {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"sub\":\"admin\",\"roles\":[\"ROLE_ADMIN\"],\"iss\":\"" + TEST_ISSUER + "\"}")
                        .getBytes(StandardCharsets.UTF_8));
        String unsignedToken = header + "." + payload + ".";

        assertThatThrownBy(() -> jwtService.parseAndValidateClaims(unsignedToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectTokenSignedWithDifferentKey() {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "AnotherCompletelyDifferentTestSigningKeyForNegativeTest123456".getBytes(StandardCharsets.UTF_8)
        );
        String forgedToken = Jwts.builder()
                .issuer(TEST_ISSUER)
                .subject("admin")
                .claim("roles", List.of("ROLE_ADMIN"))
                .signWith(otherKey, Jwts.SIG.HS256)
                .compact();

        assertThatThrownBy(() -> jwtService.parseAndValidateClaims(forgedToken))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void shouldRejectTokenWithWrongIssuer() {
        JwtService otherIssuerService = new JwtService(
                new JwtProperties(TEST_SECRET, "untrusted-other-service", 900_000L, 0L)
        );
        String tokenFromOtherIssuer = otherIssuerService.generateToken(studentUser).token();

        assertThatThrownBy(() -> jwtService.parseAndValidateClaims(tokenFromOtherIssuer))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void shouldRejectWeakSecretShorterThan256Bits() {
        String weakSecret = Base64.getEncoder().encodeToString("short-secret".getBytes(StandardCharsets.UTF_8));
        JwtProperties weakProps = new JwtProperties(weakSecret, TEST_ISSUER, 900_000L, 0L);

        assertThatThrownBy(() -> new JwtService(weakProps))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("256 bits");
    }
}
