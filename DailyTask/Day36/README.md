# Day 36: Secured Books API (In-DB BCrypt Users, Roles, `@PreAuthorize`, Custom `401`/`403` JSON)

## 📌 Summary
Secures the Books REST API with **Spring Security 6** + **Spring Data JPA (H2)**:
- **In-DB users with BCrypt** (`AppUser` entity + `DatabaseUserDetailsService` + `BCryptPasswordEncoder`)
- **Roles `USER` & `ADMIN`**:
  - Demo seeded accounts: `user / user123` (`USER`) and `admin / admin123` (`ADMIN`)
- **URL-based rules** (`SecurityFilterChain`) + **method-level `@PreAuthorize` rules** (`@EnableMethodSecurity`)
- **Custom `401 Unauthorized` & `403 Forbidden` JSON responses** (`RestAuthenticationEntryPoint` & `RestAccessDeniedHandler`)

---

## 📁 Files

```text
DailyTask/Day36/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── resources/application.properties
    │   └── java/com/hcl/books/
    │       ├── SecuredBooksApplication.java
    │       ├── entity/
    │       │   ├── AppUser.java
    │       │   └── Book.java
    │       ├── repository/
    │       │   ├── AppUserRepository.java
    │       │   └── BookRepository.java
    │       ├── dto/BookDtos.java
    │       ├── security/
    │       │   ├── SecurityConfig.java
    │       │   ├── DatabaseUserDetailsService.java
    │       │   ├── RestAuthenticationEntryPoint.java   # Custom 401 JSON
    │       │   └── RestAccessDeniedHandler.java        # Custom 403 JSON
    │       └── controller/BookController.java
    └── test/java/com/hcl/books/
        └── SecurityBooksTest.java
```

---

## 🧠 Quick Revise Notes

### 1. Access Rules Summary
| Endpoint | Rule Type | Allowed Roles | Unauthorized / Forbidden |
|---|---|---|---|
| `GET /api/public/info` | URL (`permitAll()`) | Everyone | — |
| `GET /api/books` | URL (`hasAnyRole("USER", "ADMIN")`) | `USER`, `ADMIN` | `401` JSON if unauthenticated |
| `GET /api/books/{id}` | URL + `@PreAuthorize("hasAnyRole('USER', 'ADMIN')")` | `USER`, `ADMIN` | `401` JSON if unauthenticated |
| `POST /api/books` | URL (`hasRole("ADMIN")`) | `ADMIN` only | `403` JSON for `USER` |
| `PUT /api/books/{id}` | `@PreAuthorize("hasRole('ADMIN')")` | `ADMIN` only | `403` JSON for `USER` |
| `DELETE /api/books/{id}` | `@PreAuthorize("hasRole('ADMIN')")` | `ADMIN` only | `403` JSON for `USER` |

### 2. Custom `401` vs `403`
- **`401 Unauthorized` (`AuthenticationEntryPoint`)**: User is **not logged in** or sent wrong credentials.
- **`403 Forbidden` (`AccessDeniedHandler`)**: User **is logged in** (e.g., `USER`), but lacks the required role (`ADMIN`).

---

## 🛠️ How to Run & Test

```powershell
cd "d:\HCLTech\DailyTask\Day36"
mvn test
```

Or run the server (`http://localhost:8080`) and test with `curl.exe`:
```powershell
mvn spring-boot:run
```
```powershell
# 401 JSON (no auth)
curl.exe -s -i http://localhost:8080/api/books

# 200 OK (USER)
curl.exe -s -i -u user:user123 http://localhost:8080/api/books

# 403 JSON (USER calling ADMIN-only DELETE)
curl.exe -s -i -u user:user123 -X DELETE http://localhost:8080/api/books/1

# 201 Created (ADMIN)
curl.exe -s -i -u admin:admin123 -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"Spring Patterns\",\"author\":\"K. Rao\",\"isbn\":\"978-1617294945\"}"
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day36
git commit -m "Add Day 36 - Secured Books API (BCrypt DB Users, Roles, @PreAuthorize, 401/403 JSON)"
git push origin main
```
