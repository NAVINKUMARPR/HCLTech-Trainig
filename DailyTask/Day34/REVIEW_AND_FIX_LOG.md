# Day 34: Copilot CRUD Review & Fixes (Courses API)

## 1. Single Prompt Used to Generate Initial CRUD Module
> *"Generate a Spring Boot CRUD module for managing courses (`Course` entity with `id`, `courseCode`, `title`, `instructor`, `credits`, `fee`, `active`) including repository, service, and REST controller at `/api/courses`."*

---

## 2. REST + Validation Checklist Review (6 Issues Found & Fixed)

| # | Checklist Rule | Issue in Initial Generated Code | Fix Applied in Final Code |
|---|---|---|---|
| **1** | **Never expose JPA entities on API** | Controller took and returned the `Course` `@Entity` directly, allowing clients to overwrite `id` and coupling API contracts to DB tables. | Added `CourseRequest`, `PatchCourseRequest`, and `CourseResponse` DTOs (`CourseResponse.from(entity)`). |
| **2** | **Use `201 Created` + `Location` on `POST`** | `createCourse` returned `200 OK` without a `Location` header. | Built `URI location` with `ServletUriComponentsBuilder` and returned `ResponseEntity.created(location).body(created)`. |
| **3** | **Use `204 No Content` & check `404` on `DELETE`** | `deleteCourse` returned `200 OK` and called `deleteById` blindly without checking if the row existed. | Verified existence (`CourseNotFoundException` → `404`) and returned `ResponseEntity.noContent().build()` (`204`). |
| **4** | **Validate all DTO inputs (`@Valid`)** | Controller omitted `@Valid` on `@RequestBody`, and fields had no Bean Validation annotations (`blank` titles, negative fees, bad codes accepted). | Added `@Valid` on `POST`/`PUT`/`PATCH` and `@NotBlank`, `@Pattern`, `@Size`, `@Min`/`@Max`, `@DecimalMin` on DTOs. |
| **5** | **Global `ProblemDetail` error handling** | Missing IDs threw raw `RuntimeException` (`500 Internal Server Error`) and validation errors returned unstructured default JSON. | Added `@RestControllerAdvice` (`GlobalExceptionHandler`) returning RFC 9457 `ProblemDetail` (`400` with `errors[]`, `404`, `409`). |
| **6** | **Pagination, `PATCH`, & unique conflict (`409`)** | `GET /api/courses` returned an unpaginated `List`, no `PATCH` endpoint existed, and duplicate `courseCode` caused an uncaught SQL `500`. | Added `Pageable` (`Page<CourseResponse>`), `PATCH /api/courses/{id}`, and `DuplicateCourseCodeException` → `409 Conflict`. |
