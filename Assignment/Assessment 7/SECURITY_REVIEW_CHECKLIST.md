# Security Review Checklist — Assessment 7

## 1. Sample Flawed Security Configuration (Reviewed)

The following **intentionally vulnerable** Spring Security configuration represents common mistakes found in starter JWT tutorials and generated code:

```java
// VULNERABLE SAMPLE — DO NOT USE IN PRODUCTION
@Configuration
@EnableWebSecurity
public class InsecureSecurityConfig {

    private static final String JWT_SECRET = "secret123"; // Hardcoded weak secret

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(req -> {
                CorsConfiguration c = new CorsConfiguration();
                c.setAllowedOrigins(List.of("*"));
                c.setAllowCredentials(true); // Unsafe combo with wildcard origin
                return c;
            }))
            .headers(headers -> headers.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**", "/api/auth/**", "/h2-console/**").permitAll()
                .requestMatchers("/api/admin/**").authenticated() // Missing ADMIN role check!
                .anyRequest().permitAll() // Fail-open default!
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // Plaintext passwords!
    }
}
```

---

## 2. Weaknesses & Missing Controls Identified (10 Findings — exceeds minimum of 5)

| # | Weakness / Missing Control | Severity | OWASP Reference | Risk & Impact | Remediation (Applied in Assessment 7) |
| :- | :--- | :--- | :--- | :--- | :--- |
| 1 | **Fail-open authorization (`.anyRequest().permitAll()`)** | **Critical** | A01: Broken Access Control | Any new or unlisted endpoint is silently exposed to unauthenticated internet users. | Enforce deny-by-default with `.anyRequest().authenticated()` and explicitly allowlist only `GET /api/public/info` and `POST /api/auth/login`. |
| 2 | **Missing role check on admin endpoints (`.authenticated()` instead of `.hasRole("ADMIN")`)** | **Critical** | API5: Broken Function Level Authorization | Any authenticated `STUDENT` can access `/api/admin/**` routes (horizontal/vertical privilege escalation). | Enforce `.requestMatchers("/api/admin/**").hasRole("ADMIN")` **plus** method-level `@PreAuthorize("hasRole('ADMIN')")` defense in depth. |
| 3 | **Hardcoded weak JWT secret (`"secret123"`)** | **Critical** | A02: Cryptographic Failures | Attackers can crack the HMAC secret offline in milliseconds and forge arbitrary `ROLE_ADMIN` tokens. | Externalize via `${JWT_SECRET:...}` (vault/env in prod), use >= 256-bit Base64 keys, and fail fast at startup if key length < 32 bytes. |
| 4 | **Plaintext password storage (`NoOpPasswordEncoder`)** | **Critical** | A02 / A07: Auth Failures | Database/config compromise immediately exposes every user password in cleartext. | Use `BCryptPasswordEncoder(10)` (or Argon2id for high-security systems) for salted adaptive hashing. |
| 5 | **Missing `SessionCreationPolicy.STATELESS`** | **High** | A07: Identification & Auth Failures | Spring may create `JSESSIONID` server sessions, introducing stateful cookie/CSRF risks and breaking horizontal scaling. | Explicitly configure `.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))` and verify no `Set-Cookie` header is sent. |
| 6 | **Missing JWT signature, issuer, and expiry validation (risk of `alg: none` or tampered claims)** | **Critical** | API2: Broken Authentication | Attackers can decode Base64 payload, change `roles` to `ROLE_ADMIN`, strip signature, or reuse expired/cross-service tokens. | Validate with JJWT `0.12.6` `.verifyWith(signingKey).requireIssuer(issuer).clockSkewSeconds(30).parseSignedClaims(token)`. Reject expired/tampered/unsigned tokens with `401`. |
| 7 | **Permissive CORS (`allowedOrigins("*")` + `allowCredentials(true)`)** | **High** | A05: Security Misconfiguration | Allows untrusted websites to invoke authenticated APIs from a victim's browser (Spring also rejects invalid combos or reflects origins unsafely). | Explicitly allowlist trusted origins (`app.security.allowed-origins`), restrict headers/methods, and keep `allowCredentials(false)` for Bearer-token APIs. |
| 8 | **Disabled HTTP security headers (`headers.disable()`) & potential stack trace leaks** | **Medium** | A05: Security Misconfiguration | Exposes API responses to clickjacking, MIME sniffing, caching of sensitive data, and internal framework error leakage. | Enable `X-Frame-Options: DENY`, `Content-Security-Policy`, `Referrer-Policy: no-referrer`, cache control, and set `server.error.include-stacktrace=never`. |
| 9 | **Missing custom `401`/`403` handlers & generic auth failure messages** | **Medium** | A07 / A09 | Default redirects/HTML pages confuse REST clients or reveal whether a username exists (user enumeration). | Return consistent JSON via `CustomAuthenticationEntryPoint` (`401` + `WWW-Authenticate: Bearer`), `CustomAccessDeniedHandler` (`403`), and generic `"Invalid username or password"`. |
| 10 | **Missing login rate limiting / brute-force lockout & refresh-token revocation** | **High** | API4: Unrestricted Resource Consumption | Unlimited login attempts allow credential stuffing/brute force; exposed tokens lack immediate revocation until expiry. | Documented as production requirement: add rate limiting (Bucket4j / API Gateway), account lockout/MFA, audit logging, and Redis `jti` deny-list or rotating refresh tokens in production. |

> **Additional note on CSRF**: Disabling CSRF in our **Assessment 7** project is intentional and safe **only** because authentication relies purely on the `Authorization: Bearer <jwt>` header with `SessionCreationPolicy.STATELESS` (browsers never attach Bearer headers automatically). If authentication were switched to cookies (e.g., for refresh tokens), CSRF protection (`CookieCsrfTokenRepository` / `SameSite=Strict`) would become mandatory.

> **Additional note on H2 console**: The vulnerable sample also exposes `/h2-console/**` publicly—never expose database admin consoles or unrestricted Actuator endpoints in production.

---

## 3. Security Review Checklist (Assessment 7 Verification)

### Authentication & Credentials
- [x] Test credentials only are used (`student`, `admin`); no real user credentials exist in the repo.
- [x] Passwords are encoded with `BCryptPasswordEncoder(10)` — no `NoOpPasswordEncoder` or plaintext storage.
- [x] Failed logins return a generic `"Invalid username or password"` message (prevents username enumeration).
- [x] Passwords and raw JWT tokens are never logged in application logs.
- [x] `@Valid` Bean Validation rejects blank login payloads with `400 Bad Request`.

### JWT Design & Validation
- [x] Short-lived access token TTL configured (15 minutes / 900 seconds).
- [x] Standard claims populated: `jti`, `iss`, `sub`, `roles`, `iat`, `exp`.
- [x] Sensitive data (passwords, secrets, PII) is excluded from JWT claims.
- [x] Signing key length >= 256 bits (validated at startup — fails fast on weak secrets).
- [x] Signing secret is externalized via `${JWT_SECRET:...}` environment variable (test-only placeholder clearly marked).
- [x] Signature, issuer, and expiry validated on every protected request via JJWT `0.12.6` `verifyWith(signingKey)`.
- [x] Unsigned (`alg: none`), wrong-key, wrong-issuer, tampered, and expired tokens are rejected and unit-tested.
- [x] Active user status and current authorities are reloaded from `UserDetailsService` per request.

### Authorization & Access Control
- [x] One public informational endpoint configured (`GET /api/public/info`) + public login endpoint (`POST /api/auth/login`).
- [x] Five protected endpoints configured (`/api/common/profile`, `/api/student/dashboard`, `/api/student/grades`, `/api/admin/dashboard`, `/api/admin/users`).
- [x] Two roles implemented: `ADMIN` (`ROLE_ADMIN`) and `STUDENT` (`ROLE_STUDENT`).
- [x] Both URL-level (`SecurityFilterChain`) and method-level (`@EnableMethodSecurity` + `@PreAuthorize`) checks enforced.
- [x] Deny-by-default rule (`.anyRequest().authenticated()`) protects unlisted endpoints.

### HTTP Hardening & Error Handling
- [x] `SessionCreationPolicy.STATELESS` enforced (no `JSESSIONID` / `Set-Cookie` emitted).
- [x] `httpBasic` and `formLogin` disabled for pure REST behavior.
- [x] Explicit CORS allowlist configured (`allowCredentials=false`, no wildcard `"*"` + credentials).
- [x] Security headers preserved (`X-Frame-Options: DENY`, `CSP`, `Referrer-Policy: no-referrer`, cache control).
- [x] Custom JSON handlers return `401 Unauthorized` and `403 Forbidden` without leaking stack traces.

### Production Readiness Gaps (Not Implemented in Local Demo — Documented for Prod)
- [ ] HTTPS / TLS termination enforced (HSTS enabled in production).
- [ ] Rate limiting / brute-force protection & CAPTCHA/lockout on `POST /api/auth/login`.
- [ ] Secret rotation with asymmetric keys (`RS256` / `ES256`) and JWKS endpoint.
- [ ] Persistent database user store with account lockout, MFA, and password policy enforcement.
- [ ] Centralized security event monitoring / SIEM alerting on repeated `401`/`403` anomalies.
