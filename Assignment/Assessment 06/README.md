# Assessment 6 — Spring Core, Spring Boot, and REST

## 1. Assignment Details
- **Assignment**: Assessment 6 — Spring Core, Spring Boot, and REST
- **Project**: Student Record Management REST API (`com.hcl.assessment:student-management-api:1.0.0`)
- **Tech Stack**: Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Spring Validation (Jakarta Bean Validation), H2 In-Memory Database, SpringDoc OpenAPI / Swagger UI 2.8.6, JUnit 5 & MockMvc

## 2. Student Details
- **Name**: NAVINKUMARPR
- **Email**: navinkumarpr1984@gmail.com
- **Repository**: [HCLTech-Trainig](https://github.com/NAVINKUMARPR/HCLTech-Trainig)

---

## 3. Architecture Explanation

The service follows a clean **layered architecture** powered by **Spring Core Dependency Injection (constructor injection)** so each responsibility is isolated, testable, and easy to maintain:

```text
HTTP Request
   │
   ▼
┌────────────────────────────┐
│  StudentController         │  @RestController, @Valid, HTTP verbs (GET/POST/PUT/PATCH/DELETE), OpenAPI annotations
└─────────────┬──────────────┘
              │ DTOs (StudentCreateRequest / StudentUpdateRequest / StudentPatchRequest)
              ▼
┌────────────────────────────┐
│  StudentServiceImpl        │  @Service, @Transactional, uniqueness checks, patch validation, business rules
└─────────────┬──────────────┘
              │ StudentMapper (DTO <-> Entity conversion)
              ▼
┌────────────────────────────┐
│  StudentRepository         │  @Repository extends JpaRepository<Student, Long> + derived query methods
└─────────────┬──────────────┘
              │ JPA / Hibernate
              ▼
┌────────────────────────────┐
│  Student (Entity) + H2 DB  │  @Entity mapped to table `students` with lifecycle timestamps
└────────────────────────────┘

Cross-cutting:
- GlobalExceptionHandler (@RestControllerAdvice / @ControllerAdvice) -> Standardized ApiErrorResponse (400, 404, 409, 500)
- OpenApiConfig + SpringDoc -> /v3/api-docs & /swagger-ui.html
- DataSeeder (CommandLineRunner) -> Seeds initial student records on startup
```

### Layer Responsibilities
1. **Entity (`entity/Student.java`, `entity/StudentStatus.java`)**: JPA domain model representing the `students` table with unique constraints on `roll_number` and `email`, plus `@PrePersist` / `@PreUpdate` audit timestamps. Entities are never exposed directly in REST responses.
2. **DTO & Mapper (`dto/`, `mapper/StudentMapper.java`)**: Separate immutable Java `record` DTOs for `POST` (`StudentCreateRequest`), `PUT` (`StudentUpdateRequest`), `PATCH` (`StudentPatchRequest`), `StudentResponse`, and `ApiErrorResponse`, decoupled from persistence internals.
3. **Repository (`repository/StudentRepository.java`)**: Extends `JpaRepository<Student, Long>` with derived query methods for case-insensitive roll number lookup, department/status filtering, and uniqueness validation.
4. **Service (`service/StudentService.java`, `service/impl/StudentServiceImpl.java`)**: Encapsulates business logic, transactional boundaries, duplicate roll number / email prevention (`DuplicateResourceException`), empty-patch rejection (`EmptyPatchRequestException`), and missing-record handling (`ResourceNotFoundException`).
5. **Controller (`controller/StudentController.java`)**: Exposes `/api/v1/students` REST endpoints (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), triggers `@Valid` Bean Validation on request payloads, sets `Location` headers on `201 Created`, and documents operations with OpenAPI annotations.
6. **Centralized Error Handling (`exception/GlobalExceptionHandler.java`)**: Annotated with `@RestControllerAdvice` (specialization of `@ControllerAdvice`) to return consistent `ApiErrorResponse` payloads for validation failures (`400`), malformed JSON/type mismatches (`400`), missing resources (`404`), duplicate conflicts (`409`), and unexpected errors (`500`).
7. **OpenAPI Documentation (`config/OpenApiConfig.java`)**: Configures API metadata, server URL, and SpringDoc endpoints (`/v3/api-docs` and `/swagger-ui.html`).

---

## 4. API Endpoints Summary

| Method | Endpoint | Purpose | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/students` | List all students (optional `?department=...&status=...`) | `200 OK` |
| `GET` | `/api/v1/students/{id}` | Retrieve student by ID | `200 OK` |
| `GET` | `/api/v1/students/roll/{rollNumber}` | Retrieve student by roll number | `200 OK` |
| `POST` | `/api/v1/students` | Create a new student record (`@Valid`) | `201 Created` |
| `PUT` | `/api/v1/students/{id}` | Full replacement update of a student (`@Valid`) | `200 OK` |
| `PATCH` | `/api/v1/students/{id}` | Partial update of provided fields (`@Valid`) | `200 OK` |
| `DELETE` | `/api/v1/students/{id}` | Delete a student record | `204 No Content` |
| `GET` | `/v3/api-docs` | Generated OpenAPI 3 JSON specification | `200 OK` |
| `GET` | `/swagger-ui.html` | Interactive Swagger UI documentation | `200 OK` |

---

## 5. Project Structure

```text
Assignment/Assessment 06/
├── pom.xml
├── README.md
├── API_DOCUMENTATION.md
├── TEST_AND_ENDPOINT_EVIDENCE.txt
├── openapi-spec.json
└── src/
    ├── main/
    │   ├── java/com/hcl/assessment6/student/
    │   │   ├── StudentManagementApplication.java
    │   │   ├── config/
    │   │   │   ├── DataSeeder.java
    │   │   │   └── OpenApiConfig.java
    │   │   ├── controller/
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── ApiErrorResponse.java
    │   │   │   ├── StudentCreateRequest.java
    │   │   │   ├── StudentPatchRequest.java
    │   │   │   ├── StudentResponse.java
    │   │   │   └── StudentUpdateRequest.java
    │   │   ├── entity/
    │   │   │   ├── Student.java
    │   │   │   └── StudentStatus.java
    │   │   ├── exception/
    │   │   │   ├── DuplicateResourceException.java
    │   │   │   ├── EmptyPatchRequestException.java
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── ResourceNotFoundException.java
    │   │   ├── mapper/
    │   │   │   └── StudentMapper.java
    │   │   ├── repository/
    │   │   │   └── StudentRepository.java
    │   │   └── service/
    │   │       ├── StudentService.java
    │   │       └── impl/StudentServiceImpl.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/hcl/assessment6/student/
            ├── controller/StudentControllerIntegrationTest.java
            └── service/impl/StudentServiceImplTest.java
```

---

## 6. How to Run & Verify

```bash
# Run unit and integration tests
mvn clean test

# Start the Spring Boot service
mvn spring-boot:run
```

Once running:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **H2 Console**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:studentdb`, User: `sa`, empty password)

---

## 7. Submission Artifacts & Test Summary
- **Automated Tests (`mvn clean test`)**: `11` tests run (`5` MockMvc integration tests + `6` Mockito service unit tests), `0` failures, `0` errors.
- **API Documentation**: See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) and exported OpenAPI 3 specification [openapi-spec.json](openapi-spec.json).
- **Live Endpoint Evidence**: See [TEST_AND_ENDPOINT_EVIDENCE.txt](TEST_AND_ENDPOINT_EVIDENCE.txt).
