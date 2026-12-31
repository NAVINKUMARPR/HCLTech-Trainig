# Assessment 7 — Spring Security and JWT

## 1. Assignment Details
- **Assignment**: Assessment 7 — Spring Security and JWT
- **Project**: Stateless JWT Authentication & RBAC API (`com.hcl.assessment:spring-security-jwt-demo:1.0.0`)
- **Tech Stack**: Java 21, Spring Boot 3.4.5, Spring Security 6, JJWT 0.12.6 (`HS256`), Jakarta Bean Validation, JUnit 5 & MockMvc

## 2. Student Details
- **Name**: NAVINKUMARPR
- **Email**: navinkumarpr1984@gmail.com
- **Repository**: [HCLTech-Trainig](https://github.com/NAVINKUMARPR/HCLTech-Trainig)

---

## 3. Deliverables Map

| Assessment Requirement | File / Location |
| :--- | :--- |
| 1. Draw & explain login-to-protected-request flow | [SECURITY_FLOW_DIAGRAM.md](SECURITY_FLOW_DIAGRAM.md) |
| 2. One public + at least two protected endpoints | [SecurityConfig.java](src/main/java/com/hcl/assessment7/security/config/SecurityConfig.java) & `controller/` package |
| 3. Role-based authorization (`ADMIN`, `STUDENT`) | [SecurityConfig.java](src/main/java/com/hcl/assessment7/security/config/SecurityConfig.java), [AdminController.java](src/main/java/com/hcl/assessment7/security/controller/AdminController.java), [StudentController.java](src/main/java/com/hcl/assessment7/security/controller/StudentController.java) |
| 4. Explain token expiry, signature validation & refresh-token risks | [SECURITY_FLOW_DIAGRAM.md](SECURITY_FLOW_DIAGRAM.md#5-token-expiry-signature-validation--refresh-token-risks) |
| 5. Review sample config & list >= 5 weaknesses + checklist | [SECURITY_REVIEW_CHECKLIST.md](SECURITY_REVIEW_CHECKLIST.md) |
| Test & Endpoint Evidence | [TEST_AND_ENDPOINT_EVIDENCE.txt](TEST_AND_ENDPOINT_EVIDENCE.txt) |

---

## 4. Test Credentials Only (Demo / Assessment Use)

> **WARNING**: These credentials are strictly **test-only** accounts stored in-memory with **BCrypt** hashing for local assessment verification. Never use hardcoded accounts or default secrets in production.

| Username | Test Password | Role | Access Summary |
| :--- | :--- | :--- | :--- |
| `student` | `Student@Test123!` | `ROLE_STUDENT` | Public, `/api/common/**`, `/api/student/**` (`403` on `/api/admin/**`) |
| `admin` | `Admin@Test123!` | `ROLE_ADMIN` | Public, `/api/common/**`, `/api/student/**`, `/api/admin/**` |

The JWT signing key is loaded from `${JWT_SECRET:...}` (a 256-bit+ Base64 test-only placeholder is configured in `application.properties` so the project runs out of the box; set `JWT_SECRET` via environment/vault in production).

---

## 5. Configured Endpoints

| Method | Endpoint | Access Rule | Unauthenticated | `ROLE_STUDENT` | `ROLE_ADMIN` |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `GET` | `/api/public/info` | `permitAll()` (Public) | `200 OK` | `200 OK` | `200 OK` |
| `POST` | `/api/auth/login` | `permitAll()` (Issue JWT) | `200 OK` / `401` | `200 OK` | `200 OK` |
| `GET` | `/api/common/profile` | `authenticated()` | `401` | `200 OK` | `200 OK` |
| `GET` | `/api/student/dashboard` | `hasAnyRole('STUDENT', 'ADMIN')` | `401` | `200 OK` | `200 OK` |
| `GET` | `/api/student/grades` | `hasAnyRole('STUDENT', 'ADMIN')` | `401` | `200 OK` | `200 OK` |
| `GET` | `/api/admin/dashboard` | `hasRole('ADMIN')` | `401` | `403` | `200 OK` |
| `GET` | `/api/admin/users` | `hasRole('ADMIN')` | `401` | `403` | `200 OK` |
| `*` | Any other path | `anyRequest().authenticated()` | `401` | — | — |

---

## 6. Project Structure

```text
Assignment/Assessment 07/
├── pom.xml
├── README.md
├── SECURITY_FLOW_DIAGRAM.md
├── SECURITY_REVIEW_CHECKLIST.md
├── TEST_AND_ENDPOINT_EVIDENCE.txt
└── src/
    ├── main/
    │   ├── java/com/hcl/assessment7/security/
    │   │   ├── JwtSecurityApplication.java
    │   │   ├── config/
    │   │   │   ├── JwtProperties.java
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── UserConfig.java
    │   │   ├── controller/
    │   │   │   ├── AdminController.java
    │   │   │   ├── AuthController.java
    │   │   │   ├── CommonController.java
    │   │   │   ├── PublicController.java
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── LoginRequest.java
    │   │   │   └── LoginResponse.java
    │   │   ├── exception/
    │   │   │   └── GlobalExceptionHandler.java
    │   │   └── security/
    │   │       ├── CustomAccessDeniedHandler.java
    │   │       ├── CustomAuthenticationEntryPoint.java
    │   │       ├── JwtAuthenticationFilter.java
    │   │       └── JwtService.java
    │   └── resources/
    │       └── application.properties
    └── test/
        ├── java/com/hcl/assessment7/security/
        │   ├── SecurityIntegrationTest.java
        │   └── security/
        │       └── JwtServiceTest.java
        └── resources/
            └── application.properties
```

---

## 7. How to Build, Test, and Run

```bash
# Run unit & MockMvc security integration tests
mvn clean test

# Start the API on port 8087
mvn spring-boot:run
```

> Full captured test output and live HTTP request/response evidence are documented in [TEST_AND_ENDPOINT_EVIDENCE.txt](TEST_AND_ENDPOINT_EVIDENCE.txt).
