# Concept Mandate Review Checklist (Rows 5–6)

Use this checklist when reviewing a partner's Spring Boot service during a pair code review.

---

## Row 5: REST API Design, Validation & Documentation

| # | Check | Pass Criteria | Common Anti-Pattern to Flag |
|---|---|---|---|
| **5.1** | **Resourceful URLs** | Plural nouns (`/api/books`, `/api/courses`); max 1 level of nesting (`/authors/{id}/books`) | Verbs in URLs (`/deleteBook?id=5`, `/createCourse`) |
| **5.2** | **HTTP Methods & Status Codes** | `GET` (`200`), `POST` (`201` + `Location`), `PUT`/`PATCH` (`200`), `DELETE` (`204`) | `POST` returning `200` without `Location`, `DELETE` returning `200` |
| **5.3** | **DTO Separation** | Request & response DTOs used at controller boundary | Exposing JPA `@Entity` directly in `@RequestBody` or responses |
| **5.4** | **Bean Validation** | `@Valid` on `@RequestBody` + `@NotBlank`, `@Size`, `@Min`/`@Max`, `@Pattern` / custom constraints | Accepting blank strings, negative prices/years, or invalid formats |
| **5.5** | **Global Error Handling** | `@RestControllerAdvice` returning `ProblemDetail` (`400` field errors list, `404`, `409`) | Unhandled `500` stack traces or `200 OK` wrapping error messages |
| **5.6** | **Content Negotiation / Pagination** | `Pageable` on collection `GET` endpoints; proper `Accept` / `Content-Type` handling | Unbounded `findAll()` returning every row in one JSON array |
| **5.7** | **API Documentation** | Swagger UI / OpenAPI (`@Operation`, `@ApiResponse`, `@Schema` examples) | Undocumented error responses or missing example payloads |

---

## Row 6: Spring Data JPA, Transactions, Concurrency & Migrations

| # | Check | Pass Criteria | Common Anti-Pattern to Flag |
|---|---|---|---|
| **6.1** | **Entity & Relationships** | Clean `@ManyToOne` / `@OneToMany` with `FetchType.LAZY` and explicit `@JoinColumn` | `FetchType.EAGER` on collections or missing `mappedBy` |
| **6.2** | **Repository Queries** | Derived queries (`findByAuthorContainingIgnoreCase`) and clean JPQL `@Query` with `@Param` | Native SQL string concatenation or loading all rows and filtering in Java |
| **6.3** | **N+1 Prevention** | `LEFT JOIN FETCH` or `@EntityGraph` when loading parent + child associations; `open-in-view=false` | Iterating `parent.getChildren()` in a loop without fetch join (`1 + N` queries) |
| **6.4** | **Transactions & Rollback** | `@Transactional(readOnly = true)` for reads; `@Transactional` for multi-step writes so failures roll back all steps | Separate saves without `@Transactional`, leaving partial/corrupted state on error |
| **6.5** | **Optimistic Locking** | `@Version` on entities updated concurrently; `ObjectOptimisticLockingFailureException` mapped to `409 Conflict` | Lost updates when two requests overwrite the same row |
| **6.6** | **Schema Migrations** | Flyway (`V1__...`, `V2__...`) owns DDL and `spring.jpa.hibernate.ddl-auto=validate` | `ddl-auto=update` or `create-drop` in production configs |
