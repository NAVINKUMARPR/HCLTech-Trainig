# Day 38: Security Flaw Hunt (Review & Fix 3 AI-Generated Security Configs)

## 📌 Summary
Reviews **3 flawed AI-generated Spring Security configurations**, documents every vulnerability found, and provides a verified, hardened Spring Security + JWT configuration (`HardenedSecurityConfig` + `HardenedJwtService` + `HardenedJwtFilter`).

---

## 📁 Files

```text
DailyTask/Day38/
├── 01_flaw_hunt_review.md   # All 3 flawed configs, 13 flaws identified & fixes
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── resources/application.properties
    │   └── java/com/hcl/flawhunt/
    │       ├── FlawHuntApplication.java
    │       ├── controller/DemoController.java
    │       └── security/
    │           ├── HardenedJwtService.java
    │           ├── HardenedJwtFilter.java
    │           └── HardenedSecurityConfig.java
    └── test/java/com/hcl/flawhunt/
        └── HardenedSecurityTest.java
```

---

## 🧠 Quick Revise: Top Flaws to Spot in Security Reviews

1. **Rule Ordering Bug**: Putting `/api/books/**` `permitAll()` *before* `DELETE /api/books/**` `hasRole("ADMIN")` makes `DELETE` public (first-match-wins).
2. **Fail-Open Default**: `.anyRequest().permitAll()` exposes every unlisted/future endpoint — always use `.anyRequest().authenticated()`.
3. **Weak Admin Rule**: `.requestMatchers("/api/admin/**").authenticated()` lets any `USER` in — use `.hasRole("ADMIN")`.
4. **Plaintext Passwords**: Never use `NoOpPasswordEncoder` — always use `BCryptPasswordEncoder`.
5. **Broken CORS**: `allowedOrigins("*")` + `allowCredentials(true)` is invalid/unsafe — use explicit origins and `allowCredentials(false)` for Bearer APIs.
6. **Disabled Headers**: `headers().disable()` removes `X-Frame-Options: DENY` and `nosniff`.
7. **Unverified / Weak JWTs**: Never Base64-decode claims without verifying the HMAC signature (`verifyWith(key)`) and `exp`, and enforce >= 256-bit keys.

---

## 🛠️ How to Run & Verify

```powershell
cd "d:\HCLTech\DailyTask\Day38"
mvn test
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day38
git commit -m "Add Day 38 - Security Flaw Hunt (3 Configs Reviewed, Fixed & Tested)"
git push origin main
```
