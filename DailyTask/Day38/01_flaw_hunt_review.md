# Day 38: Security Flaw Hunt (3 AI-Generated Configs Reviewed & Fixed)

---

## Config 1: URL Authorization, Rule Ordering & Password Storage

### Flawed AI-Generated Config
```java
@Configuration
public class FlawedConfig1 {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/books/**").permitAll()           // Flaw 1: shadows DELETE/POST below!
                .requestMatchers(HttpMethod.DELETE, "/api/books/**").hasRole("ADMIN")
                .requestMatchers("/api/admin/**").authenticated()       // Flaw 2: missing hasRole("ADMIN")
                .requestMatchers("/actuator/**", "/h2-console/**").permitAll() // Flaw 3: exposes internals
                .anyRequest().permitAll()                               // Flaw 4: fail-open default
            )
            .build(); // Flaw 5: no custom 401/403 JSON handlers
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // Flaw 6: plaintext passwords!
    }
}
```

### Flaws Found & Fixes
| # | Flaw | Severity | Why It's Dangerous | Fix |
|---|---|---|---|---|
| **1.1** | `/api/books/**` `permitAll()` placed **before** `DELETE /api/books/**` | **Critical** | Spring matches rules top-to-bottom; first match wins, so `DELETE` becomes public! | Put specific `DELETE`/`POST` rules **before** broader `GET` rules. |
| **1.2** | `/api/admin/**` uses `.authenticated()` instead of `.hasRole("ADMIN")` | **Critical** | Any logged-in `USER` can call admin endpoints (privilege escalation). | Use `.hasRole("ADMIN")` + `@PreAuthorize("hasRole('ADMIN')")`. |
| **1.3** | `/actuator/**` & `/h2-console/**` are `permitAll()` | **High** | Leaks environment/beans/metrics and exposes raw DB console. | Restrict `/actuator/health` only (permit) and lock `/actuator/**` to `ADMIN`; disable H2 console in prod. |
| **1.4** | `.anyRequest().permitAll()` | **Critical** | Fail-open: any newly added controller endpoint is exposed to the internet. | Always end with `.anyRequest().authenticated()`. |
| **1.5** | `NoOpPasswordEncoder` | **Critical** | Stores and compares passwords in plaintext. | Use `new BCryptPasswordEncoder(10)`. |
| **1.6** | Default HTML login redirect / empty 401 & 403 | **Medium** | REST clients get redirects or HTML instead of JSON. | Configure `AuthenticationEntryPoint` (`401`) and `AccessDeniedHandler` (`403`). |

---

## Config 2: CORS, CSRF, Sessions & Security Headers

### Flawed AI-Generated Config
```java
@Configuration
public class FlawedConfig2 {
    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())       // Flaw 1: disabled with stateful formLogin!
            .cors(cors -> cors.configurationSource(req -> {
                CorsConfiguration c = new CorsConfiguration();
                c.setAllowedOrigins(List.of("*"));
                c.setAllowCredentials(true);    // Flaw 2: wildcard origin + credentials!
                return c;
            }))
            .headers(headers -> headers.disable()) // Flaw 3: disables X-Frame-Options, nosniff, cache headers
            .formLogin(Customizer.withDefaults())  // Flaw 4: stateful session cookie without STATELESS
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .build();
    }
}
```

### Flaws Found & Fixes
| # | Flaw | Severity | Why It's Dangerous | Fix |
|---|---|---|---|---|
| **2.1** | `csrf().disable()` on stateful cookie/session (`formLogin`) | **High** | Browsers auto-send `JSESSIONID` cookies, enabling Cross-Site Request Forgery attacks. | For REST APIs use `SessionCreationPolicy.STATELESS` + Bearer JWT (no cookies); for cookie apps keep CSRF enabled. |
| **2.2** | `allowedOrigins("*")` + `allowCredentials(true)` | **High** | Illegal per CORS spec (Spring throws or allows unsafe reflection) and lets any origin attempt credentialed calls. | Explicitly list trusted origins (`http://localhost:3000`) and keep `allowCredentials(false)` for Bearer token APIs. |
| **2.3** | `headers.disable()` | **Medium** | Strips clickjacking (`X-Frame-Options: DENY`), MIME-sniffing (`nosniff`), and cache-control protections. | Keep Spring Security default security headers enabled (`frameOptions(DENY)`). |

---

## Config 3: JWT Secret, Token Parsing & Filter Handling

### Flawed AI-Generated Config
```java
public class FlawedJwtFilter extends OncePerRequestFilter {
    private static final String SECRET = "secret123"; // Flaw 1: weak hardcoded secret

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            // Flaw 2: splits payload without verifying signature (accepts alg:none or forged claims!)
            String payloadJson = new String(Base64.getDecoder().decode(token.split("\\.")[1]));
            // Flaw 3: trusts unverified username/role & never checks expiration (exp)
            String username = extractField(payloadJson, "sub");
            String role = extractField(payloadJson, "role");
            var auth = new UsernamePasswordAuthenticationToken(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(req, res); // Flaw 4: no clearContext on failure / no stateless config
    }
}
```

### Flaws Found & Fixes
| # | Flaw | Severity | Why It's Dangerous | Fix |
|---|---|---|---|---|
| **3.1** | Hardcoded weak secret `"secret123"` (< 256 bits) | **Critical** | Can be brute-forced in seconds to forge arbitrary `ADMIN` tokens. | Externalize via `${JWT_SECRET:...}` and enforce >= 32 bytes (256 bits) at startup. |
| **3.2** | Manual Base64 decoding without signature check | **Critical** | Anyone can craft `{"sub":"admin","role":"ADMIN"}` or use `alg: none` and gain admin access! | Use `Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token)`. |
| **3.3** | Never checks `exp` or reloads/verifies user | **High** | Expired or disabled accounts stay authenticated forever. | `parseSignedClaims` enforces `exp`; reload authorities or verify active status and `type == "access"`. |
| **3.4** | No `try/catch` around JWT parsing | **Medium** | Malformed/tampered tokens throw uncaught exceptions (`500`) instead of `401 Unauthorized`. | Catch `JwtException`, call `SecurityContextHolder.clearContext()`, and let `AuthenticationEntryPoint` return `401` JSON. |

---

## Combined Hardened Implementation
See [HardenedSecurityConfig.java](./src/main/java/com/hcl/flawhunt/security/HardenedSecurityConfig.java), [HardenedJwtService.java](./src/main/java/com/hcl/flawhunt/security/HardenedJwtService.java), and [HardenedSecurityTest.java](./src/test/java/com/hcl/flawhunt/HardenedSecurityTest.java) for the verified, runnable fixed code.
