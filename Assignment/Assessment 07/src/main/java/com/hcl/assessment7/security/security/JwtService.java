package com.hcl.assessment7.security.security;

import com.hcl.assessment7.security.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private static final int MIN_SECRET_BYTES = 32; // 256 bits for HS256

    private final SecretKey signingKey;
    private final String issuer;
    private final long expirationMs;
    private final long clockSkewSeconds;

    public JwtService(JwtProperties properties) {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new IllegalArgumentException("JWT signing secret must not be blank");
        }
        byte[] keyBytes = Decoders.BASE64.decode(properties.secret());
        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                    "JWT signing secret must be at least " + MIN_SECRET_BYTES + " bytes (256 bits) for HS256"
            );
        }
        if (properties.expirationMs() <= 0) {
            throw new IllegalArgumentException("JWT expiration must be greater than zero");
        }
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.issuer = properties.issuer();
        this.expirationMs = properties.expirationMs();
        this.clockSkewSeconds = Math.max(0, properties.clockSkewSeconds());
    }

    public GeneratedToken generateToken(UserDetails userDetails) {
        Instant now = Instant.now();
        return generateToken(userDetails, now, now.plusMillis(expirationMs));
    }

    public GeneratedToken generateToken(UserDetails userDetails, Instant issuedAt, Instant expiresAt) {
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String token = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(issuer)
                .subject(userDetails.getUsername())
                .claim("roles", roles)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();

        return new GeneratedToken(token, issuedAt, expiresAt, roles);
    }

    /**
     * Parses and cryptographically validates the JWT signature, issuer, and expiry.
     * Throws JwtException (including ExpiredJwtException, SignatureException, MalformedJwtException)
     * if validation fails. Also rejects unsigned tokens ("alg": "none") via verifyWith(signingKey).
     */
    public Claims parseAndValidateClaims(String token) throws JwtException {
        Jws<Claims> jws = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(issuer)
                .clockSkewSeconds(clockSkewSeconds)
                .build()
                .parseSignedClaims(token);
        return jws.getPayload();
    }

    public String extractUsername(Claims claims) {
        return claims.getSubject();
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000L;
    }

    public record GeneratedToken(
            String token,
            Instant issuedAt,
            Instant expiresAt,
            List<String> roles
    ) {
    }
}
