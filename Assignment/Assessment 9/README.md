# Assignment 9 — Logging and Monitoring

## 1. Assignment Details
- **Assignment**: Assignment 9 — Logging and Monitoring
- **Project**: SLF4J Logging, MDC Correlation ID, Log Sanitization & Actuator Monitoring (`com.hcl.assessment:logging-monitoring-demo:1.0.0`)
- **Tech Stack**: Java 21, Spring Boot 3.4.5, SLF4J + Logback, Spring Boot Actuator / Micrometer, Jakarta Bean Validation, JUnit 5 & MockMvc (`OutputCaptureExtension`)

## 2. Student Details
- **Name**: NAVINKUMARPR
- **Email**: navinkumarpr1984@gmail.com
- **Repository**: [HCLTech-Trainig](https://github.com/NAVINKUMARPR/HCLTech-Trainig)

---

## 3. Deliverables Map

| Assignment Requirement | File / Location |
| :--- | :--- |
| 1. Add SLF4J logging to a Spring Boot app | [StartupLogger.java](src/main/java/com/hcl/assessment9/monitoring/logging/StartupLogger.java), [AccountService.java](src/main/java/com/hcl/assessment9/monitoring/service/AccountService.java), [OrderService.java](src/main/java/com/hcl/assessment9/monitoring/service/OrderService.java), [logback-spring.xml](src/main/resources/logback-spring.xml) |
| 2. Appropriate log levels (startup, validation failure, service failure) | [StartupLogger.java](src/main/java/com/hcl/assessment9/monitoring/logging/StartupLogger.java) (`INFO`), [GlobalExceptionHandler.java](src/main/java/com/hcl/assessment9/monitoring/exception/GlobalExceptionHandler.java) (`WARN` vs `ERROR`) |
| 3. Request / correlation ID in diagnostic logs | [CorrelationIdFilter.java](src/main/java/com/hcl/assessment9/monitoring/logging/CorrelationIdFilter.java) (MDC `correlationId` + `X-Correlation-Id` response header) |
| 4. Review & remove passwords, tokens, unnecessary PII | [LogSanitizer.java](src/main/java/com/hcl/assessment9/monitoring/logging/LogSanitizer.java), [SANITIZED_LOG_EXTRACT.txt](SANITIZED_LOG_EXTRACT.txt) |
| 5. Production monitoring checklist | [MONITORING_CHECKLIST.md](MONITORING_CHECKLIST.md) |
| Sample sanitized log extract (real captured output) | [SANITIZED_LOG_EXTRACT.txt](SANITIZED_LOG_EXTRACT.txt) |

---

## 4. Log Level Strategy

| Scenario | Log Level | Rationale |
| :--- | :---: | :--- |
| Application startup (`ApplicationReadyEvent`) | `INFO` | Confirms service name, profile, port, and safe Actuator endpoints without dumping secrets/env vars. |
| Request completion (2xx/3xx) & business milestones | `INFO` | Operational visibility (method, path, status, duration, masked identifiers). |
| Low-level trace / lookup diagnostics | `DEBUG` | Disabled in production by default; toggled selectively when debugging an incident. |
| Validation failure (`400`), missing order (`404`), duplicate (`409`), bad login (`401`), invalid correlation ID | `WARN` | Expected client/user errors or suspicious inputs that do not mean the service itself is broken. Field names logged; raw passwords/PII excluded. |
| Downstream service failure (`503`) / unhandled exception (`500`) | `ERROR` | Actionable service fault requiring alerting/investigation; full stack trace logged server-side, safe generic error returned to caller. |

---

## 5. Sample Endpoints

| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `POST` | `/api/accounts/register` | Registers a test account; logs masked email/phone, never logs password (`201`, `400`, `409`). |
| `POST` | `/api/auth/token` | Simulates issuing a test Bearer token (`demo-user` / `DemoPass@123!`); never logs password or token (`200`, `401`). |
| `GET` | `/api/orders/{orderId}` | Returns sample order (`ORD-1001`), `404` (`ORD-9999`), or simulated downstream failure `503` (`ORD-FAIL`). |
| `GET` | `/actuator/health` | Service health & custom `OrderServiceHealthIndicator` (`/liveness`, `/readiness` enabled). |
| `GET` | `/actuator/info` | Safe app metadata. |
| `GET` | `/actuator/metrics` | Micrometer metrics index (`http.server.requests`, `jvm.memory.used`, `process.cpu.usage`, etc.). |

*(Sensitive Actuator endpoints such as `/actuator/env` and `/actuator/heapdump` are intentionally **not** exposed.)*

---

## 6. How to Build, Test, and Run

```bash
# Run unit & MockMvc OutputCapture tests
mvn clean test

# Run the application on port 8089
mvn spring-boot:run
```

See [SANITIZED_LOG_EXTRACT.txt](SANITIZED_LOG_EXTRACT.txt) for real captured logs and the sanitization before/after review, and [MONITORING_CHECKLIST.md](MONITORING_CHECKLIST.md) for the production monitoring checklist.
