# Day 35: Pair Code Review (Concept Mandate Rows 5–6)

## 📌 Summary
Provides a simple, structured **Pair Code Review** workflow against **Concept Mandate Rows 5–6**:
- **Row 5**: REST API design, status codes, DTOs, `@Valid`, `ProblemDetail`, pagination, and Swagger/OpenAPI.
- **Row 6**: Spring Data JPA relationships (`LAZY`), derived/`@Query`, `JOIN FETCH` (N+1 fix), `@Transactional` rollback, `@Version` optimistic locking, and Flyway migrations.

---

## 📁 Files

```text
DailyTask/Day35/
├── 01_concept_mandate_rows_5_6_checklist.md  # Quick pass/fail review checklist for Rows 5 & 6
├── 02_pair_code_review_report.md             # Partner swap review template + reference review of Day 33/34
└── README.md                                 # Simple revision notes & Git push commands
```

---

## 🧠 Quick Revise: 5-Minute Pair Review Steps

1. **Swap GitHub repo URLs** with your partner and clone their branch (`git clone ...`).
2. **Check Row 5 (Controller & DTOs)**:
   - Plural URLs, proper `201 + Location`, `204` on `DELETE`, `@Valid` on DTOs, `@RestControllerAdvice` returning `ProblemDetail`.
   - Confirm no `@Entity` is exposed directly in controller request/response types.
3. **Check Row 6 (JPA, Transactions & DB)**:
   - `FetchType.LAZY` on `@ManyToOne` / `@OneToMany`, `spring.jpa.open-in-view=false`.
   - Check collection loops for **N+1 queries** (`LEFT JOIN FETCH` or `@EntityGraph` used?).
   - Check multi-step writes have `@Transactional` (and roll back on failure), `@Version` handles concurrent edits (`409 Conflict`), and Flyway owns schema (`ddl-auto=validate`).
4. **Log findings** in `02_pair_code_review_report.md` (Part A) with severity (`Blocker` / `Major` / `Minor`), file/line, and a concrete fix.

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day35
git commit -m "Add Day 35 - Pair Code Review Checklist & Report (Concept Mandate Rows 5-6)"
git push origin main
```
