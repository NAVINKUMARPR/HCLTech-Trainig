# Day 35: Pair Code Review Report (Concept Mandate Rows 5–6)

---

## Part A: Partner Repo Review Template (Fill During Swap)

- **Partner Name**: `<Partner Name>`
- **Partner Repo URL**: `<https://github.com/partner/repo>`
- **Reviewed Branch / Commit**: `<main / commit-sha>`
- **Service Reviewed**: `<e.g., orders-service / books-service>`

### Scorecard Summary
| Area | Status (`PASS` / `NEEDS FIX`) | Key Notes |
|---|---|---|
| Row 5 — URLs, Methods, Status Codes | `PASS / NEEDS FIX` | |
| Row 5 — DTOs, `@Valid`, `ProblemDetail` | `PASS / NEEDS FIX` | |
| Row 6 — Entities, `LAZY`, N+1 Fix (`JOIN FETCH`) | `PASS / NEEDS FIX` | |
| Row 6 — `@Transactional`, `@Version`, Flyway | `PASS / NEEDS FIX` | |

### Findings Log (Partner Service)
| # | Severity (`Blocker` / `Major` / `Minor`) | Row Ref | File & Line | Observation | Recommended Fix |
|---|---|---|---|---|---|
| 1 | `Major` | `5.x` | `<Controller.java>` | `<What is wrong>` | `<Concrete fix>` |
| 2 | `Major` | `6.x` | `<Repository/Service.java>` | `<What is wrong>` | `<Concrete fix>` |
| 3 | `Minor` | `5.x / 6.x` | `<Config/DTO.java>` | `<What is wrong>` | `<Concrete fix>` |

---

## Part B: Reference Self-Review (Applied to `DailyTask/Day33` & `DailyTask/Day34`)

Before swapping with a partner, the checklist was run against our own recent services in this repository:

### 1. Review of `DailyTask/Day34` (`courses-crud-reviewed`) — Focus: Row 5
- **Passed**:
  - `CourseController` uses plural `/api/courses`, `201 Created` + `Location` on `POST`, `204 No Content` on `DELETE`, and `Pageable` on `GET`.
  - Input/output DTO separation (`CourseRequest`, `PatchCourseRequest`, `CourseResponse`) with `@Valid` + `GlobalExceptionHandler` returning `ProblemDetail` (`400`, `404`, `409`).
- **Findings**:
  1. **[Minor | Row 5.6]** `Page<CourseResponse>` serialized `PageImpl` directly (Spring logs `Serializing PageImpl instances as-is is not supported` warning). **Fix**: Add `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)` or return a custom `PagedResponse<T>`.
  2. **[Minor | Row 5.7]** Missing `springdoc-openapi` Swagger UI annotations on `CourseController` (present in Day 31, omitted in Day 34).
  3. **[Major | Row 6.6]** Uses H2 with `ddl-auto=create-drop` instead of Flyway + `ddl-auto=validate` (present in Day 32).

### 2. Review of `DailyTask/Day33` (`books-jpa-advanced`) — Focus: Row 6
- **Passed**:
  - `Author` ↔ `Book` uses `FetchType.LAZY` on both sides with `mappedBy = "author"` and `@JoinColumn(name = "author_id")`.
  - `open-in-view=false` is explicitly configured.
  - `AuthorRepository.findAllWithBooks()` fixes N+1 (`4` queries → `1` query via `LEFT JOIN FETCH`), and `BookRepository.findAllBy(Pageable)` uses `@EntityGraph(attributePaths = "author")`.
  - `LibraryService.borrowBook` is `@Transactional` and rolls back both `availableCopies` and `LoanRecord` on runtime exceptions; `Book` uses `@Version` mapped to `409 Conflict`.
- **Findings**:
  1. **[Minor | Row 5.4]** `LibraryController` does not validate `borrower` (`@NotBlank`) on `POST /api/books/{id}/borrow` (`@Validated` on controller + `@NotBlank` on `@RequestParam`).
  2. **[Minor | Row 5.6]** `PageImpl` serialization warning on `GET /api/books` (same `VIA_DTO` fix applies).
  3. **[Major | Row 6.6]** Uses `ddl-auto=create-drop` in H2; for production/MySQL swap in Flyway `V1__...` scripts with `ddl-auto=validate`.
