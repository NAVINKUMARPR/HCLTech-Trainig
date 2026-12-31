# Day 37: JWT Authentication (`/auth/login`, `/auth/refresh`, `/auth/logout` & `JwtAuthenticationFilter`)

## 📌 Summary
Implements stateless JWT authentication (`jjwt 0.12.6`) for the Books API:
- **`POST /auth/login`**: Authenticates username/password and issues a **5-minute access token** (`300s`) + **24-hour refresh token**
- **`POST /auth/refresh`**: Validates an active refresh token and issues a fresh 5-minute access token
- **`POST /auth/logout`**: Revokes the refresh token and blacklists the current access token `jti`
- **`JwtAuthenticationFilter`**: Validates `Authorization: Bearer <token>`, rejects **expired** and **tampered** tokens with `401 Unauthorized` JSON

---

## 📁 Files

```text
DailyTask/Day37/
├── pom.xml                                            # jjwt 0.12.6 + Spring Security + Web
├── README.md
└── src/
    ├── main/
    │   ├── resources/application.properties           # 5-min access TTL (300000 ms)
    │   └── java/com/hcl/jwtauth/
    │       ├── JwtBooksApplication.java
    │       ├── dto/AuthDtos.java
    │       ├── security/
    │       │   ├── JwtService.java                    # Sign/parse HMAC-SHA256 JWTs
    │       │   ├── TokenStore.java                    # Active refresh & revoked access jti store
    │       │   ├── JwtAuthenticationFilter.java       # OncePerRequestFilter for Bearer JWT
    │       │   └── SecurityConfig.java                # Stateless chain + 401 JSON handler
    │       └── controller/
    │           ├── AuthController.java                # /auth/login, /auth/refresh, /auth/logout
    │           └── BookController.java                # Protected GET /api/books
    └── test/java/com/hcl/jwtauth/
        └── JwtAuthFlowTest.java                       # Proves 5-min expiry, refresh, logout & tamper check
```

---

## 🧠 Quick Revise Notes

### 1. Token Lifecycle
| Endpoint | Input | What Happens |
|---|---|---|
| `POST /auth/login` | `{"username","password"}` | Issues `accessToken` (`exp = now + 5m`) + `refreshToken` (`exp = now + 24h`), saves refresh `jti` |
| `GET /api/books` | `Authorization: Bearer <accessToken>` | `JwtAuthenticationFilter` checks signature, expiry, `type="access"`, and revocation |
| `POST /auth/refresh` | `{"refreshToken"}` | Validates refresh JWT + active `jti` in `TokenStore`; returns a new 5-minute `accessToken` |
| `POST /auth/logout` | `{"refreshToken"}` + `Bearer` header | Removes refresh `jti` and adds access `jti` to revoked set |

### 2. Why Tampered & Expired Tokens Fail
- **Tampered token**: Modifying any header/payload/signature character invalidates the HMAC-SHA256 signature → `JwtException` → `SecurityContextHolder.clearContext()` → **`401 Unauthorized`**.
- **Expired token**: `exp` timestamp < current time → `ExpiredJwtException` → **`401 Unauthorized`**; client calls `/auth/refresh` to get a new access token without re-entering credentials.

*(Demo credentials: `user` / `user123`, `admin` / `admin123`.)*

---

## 🛠️ How to Run & Test

```powershell
cd "d:\HCLTech\DailyTask\Day37"
mvn test
```

Or run the server (`http://localhost:8080`):
```powershell
mvn spring-boot:run
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day37
git commit -m "Add Day 37 - JWT Login, Refresh, Logout, Filter & 5-Min Expiry Proof"
git push origin main
```
