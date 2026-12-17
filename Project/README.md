# Manuflow — Manufacturing Production & Order Tracking (Centralized Backend)

A simple, beginner-friendly **single centralized Spring Boot REST API** backed by **PostgreSQL + Spring JDBC (`JdbcTemplate`)**, built strictly using the concepts covered in `DailyTask` (Days 01–28).

---

## Project Structure

```text
Project/
├── pom.xml                                  # Single Spring Boot 3.4.5 + Java 21 Maven project (dev/prod profiles)
├── README.md
├── manuflow-api.postman_collection.json     # Ready-to-import Postman collection
├── sql/
│   ├── 01_schema.sql                        # MySQL 3NF schema, constraints, composite indexes, reporting views
│   ├── 02_seed_data.sql                     # Sample users, products, machines, shifts, materials, orders
│   └── 03_reports_and_transactions.sql      # Reporting SQL queries & SELECT ... FOR UPDATE transaction demo
└── src/
    ├── main/
    │   ├── java/com/manuflow/
    │   │   ├── ManuflowApplication.java     # Main entry point + startup settings log
    │   │   ├── config/                      # @ConfigurationProperties (AppSettingsProperties)
    │   │   ├── model/                       # Java 21 records & sealed OrderStatus
    │   │   ├── dto/                         # Request/response record DTOs with @Valid checks
    │   │   ├── exception/                   # Custom exceptions + @RestControllerAdvice
    │   │   ├── repository/                  # Simple Spring JDBC (JdbcTemplate) repositories
    │   │   ├── strategy/                    # SchedulingStrategy (@Primary & @Qualifier)
    │   │   ├── service/                     # Business rules, transactions, Streams & CompletableFuture
    │   │   └── controller/                  # REST endpoints (200, 201 + Location, 204, 400, 404, 409)
    │   └── resources/
    │       ├── application.properties       # Default profile (dev) & Actuator exposure
    │       ├── application-dev.properties   # Local MySQL & dev app.settings.*
    │       └── application-prod.properties  # Prod MySQL & prod app.settings.*
    └── test/
        ├── java/com/manuflow/ManuflowApiTests.java
        └── resources/
            ├── application-test.properties  # H2 (MODE=MySQL) for fast automated tests
            ├── schema-test.sql
            └── data-test.sql
```

---

## DailyTask Concepts Used

| DailyTask | Concept | Where Used in `Project` |
|---|---|---|
| Days 01–03 | Java 21 & Maven profiles (`dev` / `prod`) | `pom.xml`, `application-*.properties` |
| Days 04–06 | OOP layered packages & custom exceptions | `model/`, `service/`, `controller/`, `exception/` |
| Days 07–08 | `List`, `Map`, `TreeMap`, `Map.merge`, `Comparator` | `DashboardService`, `EarliestDueDateStrategy`, `PrioritySchedulingStrategy` |
| Days 09–10 | Try-with-resources & `StringBuilder` | `DashboardService.exportOeeCsv`, `DispatchService`, `ShopFloorService` |
| Days 13–14 | Streams & Collectors (`groupingBy`, `partitioningBy`, `averagingDouble`) | `DashboardService.getOeeDashboard` |
| Day 15 | `java.time` (`LocalDate`, `ChronoUnit`) & `Optional` | `ProductionEntry.isEffectivelyLocked`, repositories/services |
| Day 16 | `ExecutorService` + `CompletableFuture.allOf` + `.exceptionally()` | `DashboardService.getOeeDashboard` |
| Day 17 | `sealed interface`, `record`, pattern-matching `switch`, text blocks | `OrderStatus`, all `dto/` & `model/` records |
| Days 18–24 | MySQL 3NF schema, `CHECK`/`UNIQUE`/`DEFAULT`, composite indexes, `VIEW`s, `ON DELETE CASCADE`, `SELECT ... FOR UPDATE` | `sql/*.sql`, `OrderRepository.findProductionOrderForUpdate` |
| Day 25 | Spring DI with constructor injection, `@Primary`, `@Qualifier` | `OrderService` + `SchedulingStrategy` |
| Day 26 | Spring Boot Web + Actuator (`/actuator/health`, `/actuator/conditions`), `@ConfigurationProperties`, profiles | `AppSettingsProperties`, `application*.properties` |
| Days 27–28 | Clean REST API (`/api/v1/...`), `@Valid`, `201 + Location`, `204`, Postman collection | All `*Controller.java`, `manuflow-api.postman_collection.json` |

---

## How to Run

### 1. Run Automated Tests (No PostgreSQL setup needed — uses H2 in PostgreSQL mode)

```powershell
cd D:\HCLTech\Project
mvn test
```

### 2. Run Locally with PostgreSQL

1. Create and seed the PostgreSQL database (`manuflow_db`):
   ```powershell
   $psql = "C:\Program Files\PostgreSQL\16\bin\psql.exe"
   & $psql -U postgres -c "CREATE DATABASE manuflow_db;"
   & $psql -U postgres -d manuflow_db -f D:\HCLTech\Project\sql\01_schema.sql
   & $psql -U postgres -d manuflow_db -f D:\HCLTech\Project\sql\02_seed_data.sql
   ```
2. Set your PostgreSQL password, then start the single centralized server:
   ```powershell
   cd D:\HCLTech\Project
   $env:DB_PASSWORD="your_postgres_password"
   mvn spring-boot:run
   ```
3. Server runs on `http://localhost:8081`.
   - Settings: `GET http://localhost:8081/api/v1/settings`
   - Health: `GET http://localhost:8081/actuator/health`
   - Auto-config conditions: `GET http://localhost:8081/actuator/conditions`
   - Import `manuflow-api.postman_collection.json` into Postman to test all endpoints.

---

## Main REST Endpoints (`/api/v1`)

| Area | Endpoints |
|---|---|
| **Auth & Users** | `POST /auth/register`, `POST /auth/login`, `GET /users`, `GET /users/{id}`, `PATCH /users/{id}/status?active=true` |
| **Master Data** | `GET/POST /products`, `GET/PUT/DELETE /products/{id}`, `GET/POST /machines`, `GET/POST /shifts`, `GET/POST /materials`, `GET /settings` |
| **Orders & Planning** | `GET/POST /orders`, `GET /orders/{id}`, `POST /production-orders`, `GET /production-orders/{id}`, `POST /production-orders/schedule?policy=PRIORITY` |
| **Shop Floor & Quality** | `GET/POST /allocations`, `POST /shifts/{shiftId}/entries`, `POST /entries/{entryId}/unlock-correct`, `POST /material-consumptions`, `POST /inspections` |
| **Dispatch & Dashboard** | `POST /dispatches`, `GET /orders/{id}/dispatches`, `GET /dashboard/oee`, `GET /dashboard/oee/export`, `GET /audit-logs` |
