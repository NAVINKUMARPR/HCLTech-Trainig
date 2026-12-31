# Assessment 8 — Defect, Coverage & Code Quality Summary

---

## 1. Test Execution Summary (`mvn clean test`)

| Test Suite | Type | Tests Run | Passed | Failed | Skipped | What It Covers |
|---|---|---:|---:|---:|---:|---|
| `GradeCalculatorTest` | JUnit 5 Unit + `@ParameterizedTest` | 18 | 18 | 0 | 0 | Boundary marks (`0, 49, 50, 74, 75, 100`), `isPassing`, out-of-range (`-1, -50, 101, 200`), `calculateAverage` (`null`, empty, `null` item, rounding) |
| `StudentServiceMockitoTest` | JUnit 5 + Mockito (`@Mock`) | 5 | 5 | 0 | 0 | `StudentRepository` mocked; verifies normalization, grade calculation, duplicate `409` guard (`never().save`), `404` missing student, mark updates |
| `StudentControllerIntegrationTest` | `@SpringBootTest` + `MockMvc` | 4 | 4 | 0 | 0 | End-to-end `POST` (`201` + `Location`), `GET`, `PATCH` boundary `74 -> 75`, `400` validation `ProblemDetail`, `404`, `409` conflict, `grade-preview` |
| **Total** | | **27** | **27** | **0** | **0** | Reports saved in `reports/surefire/` |

---

## 2. JaCoCo Code Coverage Report (`reports/jacoco/index.html`, `jacoco.csv`)

| Class / Component | Instructions Covered | Branches Covered | Lines Covered |
|---|---:|---:|---:|
| `GradeCalculator` | 95 / 95 (**100%**) | 18 / 18 (**100%**) | 23 / 23 (**100%**) |
| `StudentController` | 64 / 64 (**100%**) | — | 16 / 16 (**100%**) |
| `StudentService` | 100 / 105 (95.2%) | 2 / 2 (**100%**) | 21 / 21 (**100%**) |
| `GlobalExceptionHandler` | 87 / 88 (98.9%) | 1 / 2 (50.0%) | 26 / 26 (**100%**) |
| `StudentDtos` (4 records) | 62 / 62 (**100%**) | — | 10 / 10 (**100%**) |
| `Student` entity | 45 / 53 (84.9%) | — | 19 / 23 (82.6%) |
| `StudentGradeApplication` | 3 / 8 (37.5%) | — | 1 / 3 (33.3%) |
| **Overall Project** | **478 / 497 (96.2%)** | **21 / 22 (95.5%)** | **138 / 144 (95.8%)** |

### What Code Coverage DOES Prove
1. **Execution reachability**: Confirms which instructions, lines, and `if/else` branches were actually executed during the test run.
2. **Untested gap detection**: Exposed an untested `marksList == null` branch in `GradeCalculator` and an untested `DuplicateRollNumberException` HTTP `409` path in `GlobalExceptionHandler` during the first run — adding tests for those raised `GradeCalculator` to **100% branch coverage** and `GlobalExceptionHandler` to **100% line coverage**.

### What Code Coverage Does NOT Prove
1. **Correctness of business requirements**: If `PASS_MARK` were mistakenly set to `40` instead of `50` and tests also expected `40`, JaCoCo would still show `100%` coverage even though the logic is wrong.
2. **Assertion strength**: Executing a line without asserting its output or side effects still counts as "covered".
3. **Runtime / concurrency / DB behavior**: Line coverage does not verify race conditions, SQL constraints under real MySQL, or production performance/security.

---

## 3. Code Quality Scan (`maven-checkstyle-plugin 3.6.0` — `google_checks.xml`)

Full XML output saved in `reports/checkstyle/checkstyle-result.xml`.

### Initial Scan Defects Found & Fixed
- **4 × `LineLengthCheck`** (`StudentController.java:46`, `GlobalExceptionHandler.java:22,26,35` exceeded 100 chars): **Fixed** by wrapping long lines; re-scan confirmed **0 `LineLengthCheck` warnings**.

### Severity Classification of Remaining Findings
| Severity | Rule / Finding | Count | Classification & Action |
|---|---|---:|---|
| **Critical / High** | Security, resource-leak, or bug-risk findings | **0** | None detected. |
| **Medium** | Readability / line-length violations (`LineLengthCheck` > 100 chars) | **0** *(was 4)* | **Fixed** all 4 occurrences in controller and exception handler. |
| **Low (Style)** | `IndentationCheck` (Google 2-space rule vs project's 4-space Java convention) | **184** | **Accepted / Style preference** — project consistently uses standard 4-space Java indentation; would configure custom Checkstyle `Indentation` = 4 in team CI. |
| **Low (Docs)** | `MissingJavadocTypeCheck` (14) & `MissingJavadocMethodCheck` (14) | **28** | **Low priority** — public service/controller Javadocs can be added before library publication; internal DTOs/exceptions are self-descriptive. |
