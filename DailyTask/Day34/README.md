# Day 34: Copilot CRUD Generation, REST + Validation Review & Fixes

## 📌 Summary
Demonstrates generating a full Spring Boot CRUD module (`/api/courses`) from a single prompt, auditing it against a **REST + Bean Validation checklist**, and fixing **6 common AI/Copilot issues** (verified by MockMvc integration tests).

---

## 📁 Files

```text
DailyTask/Day34/
├── pom.xml
├── REVIEW_AND_FIX_LOG.md              # Single prompt + 6 issues found & fixed
├── README.md
└── src/
    ├── main/
    │   ├── resources/application.properties
    │   └── java/com/hcl/courses/
    │       ├── CourseCatalogApplication.java
    │       ├── entity/Course.java
    │       ├── repository/CourseRepository.java
    │       ├── dto/
    │       │   ├── CourseRequest.java
    │       │   ├── PatchCourseRequest.java
    │       │   └── CourseResponse.java
    │       ├── exception/
    │       │   ├── CourseNotFoundException.java
    │       │   ├── DuplicateCourseCodeException.java
    │       │   └── GlobalExceptionHandler.java
    │       ├── service/CourseService.java
    │       └── controller/CourseController.java
    └── test/java/com/hcl/courses/
        └── CourseControllerIntegrationTest.java
```

---

## 🧠 Quick Revise: REST + Validation Checklist

1. **DTOs over Entities**: Never expose `@Entity` directly on `@RequestBody` or response payloads.
2. **Status Codes**:
   - `GET` → `200 OK` (use `Pageable` for collections)
   - `POST` → `201 Created` + `Location` header
   - `PUT` / `PATCH` → `200 OK`
   - `DELETE` → `204 No Content` (`404 Not Found` if ID doesn't exist)
3. **Input Validation**: Always pair `@Valid` on `@RequestBody` with DTO annotations (`@NotBlank`, `@Pattern`, `@Size`, `@Min`/`@Max`, `@DecimalMin`).
4. **Error Handling**: Use `@RestControllerAdvice` returning RFC 9457 `ProblemDetail` (`400` with `errors[]`, `404` not found, `409` duplicate unique key).

*(See [REVIEW_AND_FIX_LOG.md](./REVIEW_AND_FIX_LOG.md) for the before/after breakdown of all 6 fixes.)*

---

## 🛠️ How to Run & Verify

```powershell
cd "d:\HCLTech\DailyTask\Day34"
mvn test
```

Or run the API server (`http://localhost:8080/api/courses`):
```powershell
mvn spring-boot:run
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day34
git commit -m "Add Day 34 - Courses CRUD Module, REST + Validation Review & 6 Fixes"
git push origin main
```
