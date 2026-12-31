# Security Flow Diagram & JWT Concepts — Assessment 7

## 1. Login-to-Protected-Request Flow (Mermaid Sequence Diagram)

```mermaid
sequenceDiagram
    autonumber
    actor Client as Client (Postman / curl / SPA)
    participant Filter as JwtAuthenticationFilter<br/>(OncePerRequestFilter)
    participant Chain as SecurityFilterChain &<br/>AuthorizationFilter
    participant AuthCtrl as AuthController<br/>(/api/auth/login)
    participant AuthMgr as AuthenticationManager<br/>(DaoAuthenticationProvider)
    participant UDS as UserDetailsService &<br/>BCryptPasswordEncoder
    participant JwtSvc as JwtService<br/>(JJWT 0.12.6 / HS256)
    participant Ctx as SecurityContextHolder
    participant ApiCtrl as Protected Controller<br/>(/api/student/** or /api/admin/**)

    Note over Client,ApiCtrl: Phase 1 — Public Request (No Token Required)
    Client->>Chain: GET /api/public/info
    Chain-->>Client: 200 OK (Public info JSON)

    Note over Client,ApiCtrl: Phase 2 — Login & Token Issuance (POST /api/auth/login)
    Client->>AuthCtrl: POST /api/auth/login {username, password}
    AuthCtrl->>AuthMgr: authenticate(UsernamePasswordAuthenticationToken)
    AuthMgr->>UDS: loadUserByUsername(username) & verify BCrypt hash
    alt Invalid credentials
        UDS-->>AuthMgr: BadCredentialsException
        AuthMgr-->>Client: 401 Unauthorized (Generic error, no user enumeration)
    else Valid credentials
        UDS-->>AuthMgr: UserDetails + GrantedAuthorities (ROLE_STUDENT / ROLE_ADMIN)
        AuthMgr-->>AuthCtrl: Authenticated Principal
        AuthCtrl->>JwtSvc: generateToken(userDetails)
        JwtSvc-->>AuthCtrl: Signed HS256 JWT (jti, iss, sub, roles, iat, exp=15m)
        AuthCtrl-->>Client: 200 OK {tokenType: "Bearer", accessToken, expiresAt, ...}
    end

    Note over Client,ApiCtrl: Phase 3 — Protected Request With Bearer JWT
    Client->>Filter: GET /api/admin/dashboard<br/>Authorization: Bearer <accessToken>
    Filter->>JwtSvc: parseAndValidateClaims(token)
    JwtSvc->>JwtSvc: Verify HS256 signature, issuer (iss), expiry (exp + skew)
    alt Missing / Expired / Tampered / Wrong Issuer
        JwtSvc-->>Filter: JwtException / ExpiredJwtException / SignatureException
        Filter->>Ctx: clearContext() + set auth.error attribute
        Filter-->>Client: 401 Unauthorized (CustomAuthenticationEntryPoint JSON)
    else Valid JWT
        JwtSvc-->>Filter: Verified Claims (sub, roles, jti, iat, exp)
        Filter->>UDS: loadUserByUsername(sub) (verify enabled & current roles)
        Filter->>Ctx: setAuthentication(UsernamePasswordAuthenticationToken)
        Ctx->>Chain: Authorization check (hasRole('ADMIN') + @PreAuthorize)
        alt Insufficient role (e.g., STUDENT calling /api/admin/dashboard)
            Chain-->>Client: 403 Forbidden (CustomAccessDeniedHandler JSON)
        else Role authorized
            Chain->>ApiCtrl: Forward request
            ApiCtrl-->>Client: 200 OK (Protected JSON payload)
        end
    end
```

---

## 2. Request Decision Flowchart

```mermaid
flowchart TD
    A["Incoming HTTP Request"] --> B{"Public Endpoint?<br/>(GET /api/public/info or POST /api/auth/login)"}
    B -- Yes --> C["Skip Auth Requirement"]
    C --> D["Controller Returns 200 OK<br/>(or 401 on bad login)"]

    B -- No --> E{"Authorization Header<br/>starts with 'Bearer '?"}
    E -- No --> F["401 Unauthorized<br/>(CustomAuthenticationEntryPoint)"]

    E -- Yes --> G["JwtService: Verify HS256 Signature,<br/>Issuer (iss), and Expiration (exp)"]
    G -- Invalid / Expired / Tampered --> F
    G -- Valid --> H["Load UserDetails & Verify Enabled/Unlocked"]
    H -- Disabled / Missing --> F
    H -- Active --> I["Populate SecurityContextHolder<br/>(Stateless — per-request only)"]
    I --> J{"Role & @PreAuthorize Check<br/>Passes?"}
    J -- No --> K["403 Forbidden<br/>(CustomAccessDeniedHandler)"]
    J -- Yes --> L["Execute Protected Controller<br/>Return 200 OK"]
```

---

## 3. ASCII Fallback Diagram

```text
CLIENT                        SPRING SECURITY FILTER CHAIN                     APPLICATION
  |                                        |                                        |
  |--- GET /api/public/info -------------->| permitAll() -------------------------->| 200 OK
  |                                        |                                        |
  |--- POST /api/auth/login -------------->| permitAll() -------------------------->| AuthManager + BCrypt
  |<-- 200 OK { Bearer JWT, exp: 15m } ----|                                        | JwtService signs HS256
  |                                        |                                        |
  |--- GET /api/student/dashboard -------->| JwtAuthenticationFilter                |
  |    Authorization: Bearer <token>       |  1. Verify signature, iss, exp         |
  |                                        |  2. Load active UserDetails            |
  |                                        |  3. Set SecurityContext (STATELESS)    |
  |                                        |  4. Check hasAnyRole(STUDENT, ADMIN) ->| 200 OK (Student data)
  |                                        |                                        |
  |--- GET /api/admin/dashboard ---------->| Student token lacks ROLE_ADMIN ------->| 403 Forbidden
  |--- GET /api/admin/dashboard ---------->| Missing / Expired / Tampered token --->| 401 Unauthorized
```

---

## 4. Step-by-Step Explanation

1. **Client sends credentials (`POST /api/auth/login`)**: Credentials are sent over HTTPS in production inside a JSON body (never in URL query parameters where they leak into logs/history).
2. **`AuthenticationManager` verifies identity**: Spring delegates to `DaoAuthenticationProvider`, which loads the user via `UserDetailsService` and checks the password against its **BCrypt** hash (constant-time resistant against timing attacks). Invalid passwords and unknown usernames both return the exact same generic `401` error message to prevent username enumeration.
3. **`JwtService` mints a signed access token**: On success, a compact JWT (`header.payload.signature`) is signed using `HS256` with a >= 256-bit key. Standard claims include `jti` (unique token ID), `iss` (issuer), `sub` (username), `roles`, `iat` (issued-at), and `exp` (expiry = 15 minutes).
4. **Client attaches the Bearer token**: For every protected request, the client includes `Authorization: Bearer <accessToken>`. Because `SessionCreationPolicy.STATELESS` is configured, no `JSESSIONID` cookie or server HTTP session is ever created.
5. **`JwtAuthenticationFilter` runs once per request**: Positioned before `UsernamePasswordAuthenticationFilter`, it extracts the token, validates its cryptographic signature, issuer, and expiry, confirms the user account is still active via `UserDetailsService`, and populates `SecurityContextHolder` for the duration of that single request only.
6. **Authorization enforces least privilege**: URL-level rules in `SecurityFilterChain` **and** method-level `@PreAuthorize` annotations verify roles (`ROLE_ADMIN` vs `ROLE_STUDENT`). Any unmapped endpoint hits `.anyRequest().authenticated()` (deny-by-default).
7. **Consistent JSON error responses**: Missing, malformed, expired, or tampered tokens return `401 Unauthorized` (with `WWW-Authenticate: Bearer`) via `CustomAuthenticationEntryPoint`. Authenticated users lacking the required role receive `403 Forbidden` via `CustomAccessDeniedHandler`.

---

## 5. Token Expiry, Signature Validation & Refresh-Token Risks

### A. Token Expiry (`exp`, `iat`, `jti`, Clock Skew)
- **Why expiry is essential**: A stolen JWT stays valid until it expires because stateless servers do not look up a session table by default. Keeping access-token lifetime short (**15 minutes / 900 seconds** in this demo; typically 5–15 minutes in production) strictly limits the blast radius of token theft.
- **Claims used**:
  - `iat` (Issued At): records when the token was minted (useful for rejecting tokens issued before a password change).
  - `exp` (Expiration Time): hard cutoff after which `JwtService` throws `ExpiredJwtException` (`401 Unauthorized`).
  - `jti` (JWT ID): unique UUID per token enabling future deny-list/revocation tracking and audit correlation.
- **Clock skew**: Distributed servers drift slightly, so we allow a small, bounded skew (`30` seconds in `application.properties`, `0` seconds in unit tests). Never configure large skew windows (e.g., hours).
- **Revocation trade-off**: Pure JWTs cannot be revoked immediately before `exp`. Mitigations include short TTLs, checking active account status in `JwtAuthenticationFilter`, password-change timestamp checks, or a Redis `jti` deny-list for high-security logout/incident response.

### B. Signature Validation
- **Structure**: A JWT is three Base64URL-encoded segments: `header.payload.signature`. **Base64URL is encoding, NOT encryption** — anyone who intercepts a JWT can read its payload! Never place passwords, SSNs, API keys, or sensitive PII inside JWT claims.
- **What signature validation proves**: Recomputing the signature over `base64Url(header) + "." + base64Url(payload)` proves **integrity** (no field such as `roles` was modified) and **authenticity** (it was created by a party holding the signing key).
- **Common attacks prevented in this project**:
  - **Tampered payload / privilege escalation**: Changing `ROLE_STUDENT` to `ROLE_ADMIN` breaks the signature and raises `SignatureException` -> `401`.
  - **`alg: none` bypass**: JJWT 0.12.6 `parser().verifyWith(signingKey)` strictly requires a valid cryptographic signature matching the key and rejects unsigned tokens.
  - **Algorithm confusion (`RS256` -> `HS256`)**: Enforcing the exact key type (`SecretKey` for HMAC) prevents attackers from tricking a server into verifying an HS256 token using a public RSA key.
  - **Weak brute-forceable secret**: `JwtService` fails fast at startup if the decoded secret is shorter than 32 bytes (256 bits).
  - **Cross-service token reuse**: `.requireIssuer("hcl-assessment7-api")` rejects validly signed tokens minted for a different service/issuer.
- **HS256 vs RS256/ES256**: `HS256` (symmetric) is simple and fast when one service issues and verifies tokens. In multi-service/microservices architectures, prefer **asymmetric signing (`RS256` or `ES256`)** so only the auth server holds the private key while resource servers verify with the public key (e.g., via JWKS).

### C. Refresh-Token Risks & Recommended Mitigations

> Note: This demo intentionally issues short-lived **access tokens only** rather than implementing an insecure stateless refresh token. Below is the risk analysis and production design required if refresh tokens are added.

| Risk | How It Happens | Recommended Mitigation |
| :--- | :--- | :--- |
| **Token Theft / XSS Exposure** | Refresh token stored in `localStorage` or `sessionStorage` is stolen by injected JavaScript. | Store refresh tokens in `HttpOnly`, `Secure`, `SameSite=Strict` (or `Lax`) cookies—never `localStorage`. |
| **Long-Lived Account Takeover** | Refresh tokens last days/weeks, giving attackers persistent access if leaked. | Apply idle timeout + absolute session lifetime; keep access tokens short-lived (5–15 min). |
| **Replay & Lack of Rotation** | Same stolen refresh token is reused repeatedly without detection. | Use **Refresh Token Rotation** (issue a new refresh token on every exchange and invalidate the old one). |
| **Unnoticed Theft (No Reuse Detection)** | Both attacker and victim hold valid tokens simultaneously. | Track token families server-side (DB/Redis). If a rotated/used token is replayed, **revoke the entire family** and force re-login. |
| **No Server-Side Revocation** | Compromised token remains valid after logout or password reset. | Store hashed refresh tokens server-side (SHA-256) so logout, password change, or admin action immediately revokes them. |
| **CSRF on Cookie Refresh Endpoint** | Browser automatically sends refresh cookie on cross-origin POST requests. | Enforce `SameSite=Strict/Lax`, verify `Origin` header, and require a CSRF token or double-submit header on `/refresh`. |
| **Scope Escalation** | Refresh flow re-grants old elevated roles after a user was demoted. | Re-read current roles/status from the database when issuing a new access token from a refresh token. |
