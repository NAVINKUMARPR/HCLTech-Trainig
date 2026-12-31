# Assessment 5 — SQL and Database

## 1. Assignment Details
- **Assignment Number**: Assignment 5 — SQL and Database
- **Database Schema**: `test_college_db` (Student, Course, and Enrollment relational database)
- **SQL Compatibility**: MySQL 8.0 & H2 (`MODE=MySQL`)

## 2. Student Details
- **Name**: NAVINKUMARPR
- **Email**: navinkumarpr1984@gmail.com
- **Repository**: [HCLTech-Trainig](https://github.com/NAVINKUMARPR/HCLTech-Trainig)

---

## 3. Problem Statement & Requirements Checklist
1. **Table Design**: Design `student`, `course`, and `enrollment` tables with primary keys and foreign-key relationships.
2. **Seed Data**: Insert at least **10 student records** (12 inserted) and **5 course records** (6 inserted), plus 16 enrollment records.
3. **Filtering Queries**: Write `SELECT` queries using `WHERE`, `IN`, `BETWEEN`, and `LIKE`.
4. **Join Queries**: Write `INNER JOIN` and `LEFT JOIN` queries to display student-course information.
5. **Aggregation Report**: Use `GROUP BY`, `HAVING`, `COUNT`, and `AVG` to produce a course-wise report.
6. **Transaction Control**: Demonstrate a transaction using `COMMIT` and `ROLLBACK` in a test database (`test_college_db`).

---

## 4. Submission Artifacts

```text
Assignment/Assessment 05/
├── assignment5_sql_database.sql   # Complete SQL script (DDL, inserts, queries, transactions)
├── SCHEMA_DIAGRAM.md              # Mermaid ER diagram, ASCII schema diagram, and constraints
├── QUERY_OUTPUTS.txt              # Captured execution outputs from H2 (test_college_db)
└── README.md                      # Submission summary, normalization & transaction explanations
```

---

## 5. Schema Diagram (ER Overview)

```mermaid
erDiagram
    STUDENT ||--o{ ENROLLMENT : "enrolls via (1:N)"
    COURSE  ||--o{ ENROLLMENT : "receives (1:N)"

    STUDENT {
        INT student_id PK
        VARCHAR student_name
        VARCHAR email UK
        VARCHAR department
        DATE admission_date
        DECIMAL gpa
    }

    COURSE {
        INT course_id PK
        VARCHAR course_code UK
        VARCHAR course_name
        VARCHAR department
        INT credits
        DECIMAL course_fee
    }

    ENROLLMENT {
        INT enrollment_id PK
        INT student_id FK
        INT course_id FK
        DATE enrollment_date
        DECIMAL score
        VARCHAR grade
        VARCHAR status
    }
```

See [SCHEMA_DIAGRAM.md](SCHEMA_DIAGRAM.md) for the full ASCII diagram and constraint specifications.

---

## 6. Normalization Explanation (1NF -> 2NF -> 3NF)

Suppose all student, course, and enrollment information started in a single unnormalized table:
`student_course_flat(student_id, student_name, email, student_dept, courses_list, scores_list)`

1. **First Normal Form (1NF) — Atomic Values**:
   - Eliminate repeating groups / comma-separated lists (`courses_list`, `scores_list`) so every cell holds a single atomic value and each row represents one student–course enrollment.
   - Composite key candidate: `(student_id, course_id)`.

2. **Second Normal Form (2NF) — Eliminate Partial Dependencies**:
   - In a combined enrollment table with key `(student_id, course_id)`, `student_name`, `email`, `student_dept`, and `gpa` depend **only on `student_id`**, while `course_name`, `credits`, and `course_fee` depend **only on `course_id`**.
   - Splitting into `student`, `course`, and the junction table `enrollment` ensures every non-key attribute depends on the **entire primary key** of its table, removing update and insertion anomalies (e.g., we can insert Course `CS405` before any student enrolls in it).

3. **Third Normal Form (3NF) — Eliminate Transitive Dependencies**:
   - Every non-key column in `student` (`student_name`, `email`, `department`, `admission_date`, `gpa`), `course` (`course_code`, `course_name`, `department`, `credits`, `course_fee`), and `enrollment` (`student_id`, `course_id`, `enrollment_date`, `score`, `grade`, `status`) depends **directly and solely on its own primary key** (no non-key column determines another non-key column across entities).
   - Separating `enrollment` also cleanly resolves the **many-to-many (M:N)** relationship between `student` and `course` into two **one-to-many (1:N)** foreign-key relationships (`student -> enrollment` and `course -> enrollment`) with `UNIQUE (student_id, course_id)`.

---

## 7. Transaction Behavior Explanation (`COMMIT` and `ROLLBACK`)

A database **transaction** groups one or more SQL statements into an **atomic** unit of work following **ACID** properties (*Atomicity, Consistency, Isolation, Durability*):

- **`BEGIN`** disables immediate autocommit for the block and starts an explicit transaction boundary.
- **Uncommitted Visibility & Isolation**: Inside an open transaction, DML changes (`UPDATE`, `DELETE`, `INSERT`) are visible to the current session so they can be verified with `SELECT`, while other concurrent sessions do not see uncommitted changes.
- **`ROLLBACK` (Undo — Section 6A)**:
  - In `test_college_db`, Course `205` (`ME105`) started with `course_fee = 4200.00` and Enrollment `1015` existed (`COMPLETED`).
  - Inside `BEGIN;`, the script increased the fee by 20% to `5040.00` and deleted Enrollment `1015` (verified via `SELECT` returning `5040.00` and `0` rows).
  - Executing `ROLLBACK;` discarded all changes in the transaction log, restoring `course_fee` to `4200.00` and bringing back Enrollment `1015`.
- **`COMMIT` (Persist — Section 6B)**:
  - Student `111` (`Aditya Rao`) started with `gpa = 7.60` and `0` enrollments.
  - Inside `BEGIN;`, the script inserted Enrollment `1017` (`CS405`, `ENROLLED`) and updated `gpa` to `7.85`.
  - Executing `COMMIT;` made both changes atomic and durable together—either both succeed and persist, or neither does.

---

## 8. Key Query Outputs Summary

Full tabular output for every statement is recorded in [QUERY_OUTPUTS.txt](QUERY_OUTPUTS.txt). Highlights:

- **`WHERE` (`gpa >= 8.50`)**: Returns 6 high-achieving students (`102 Ananya Iyer` at `9.40` down to `108 Sneha Kulkarni` at `8.60`).
- **`IN` (`department IN ('Computer Science', 'Information Technology')`)**: Returns 7 students across CS and IT.
- **`BETWEEN` (`course_fee BETWEEN 5000.00 AND 6500.00`)**: Returns 4 courses (`IT301`, `CS101`, `CS202`, `EC201`).
- **`LIKE` (`student_name LIKE 'A%'`)**: Returns 4 students (`Aarav Sharma`, `Aditya Rao`, `Ananya Iyer`, `Arjun Patel`).
- **`INNER JOIN` vs `LEFT JOIN`**:
  - `INNER JOIN` returns **16 rows** (only matched student–course enrollments).
  - `LEFT JOIN` from `student` returns **18 rows**, surfacing unenrolled students (`111 Aditya Rao`, `112 Niharika Bose`) with `NOT_ENROLLED`.
  - `LEFT JOIN` from `course` returns **17 rows**, surfacing course `206 CS405 Applied Machine Learning` with `null` student columns.
- **`GROUP BY`, `HAVING`, `COUNT`, `AVG`**:
  - Full course-wise report shows all 6 courses (`CS101`: 4 / `89.75`, `CS202`: 4 / `83.75`, `IT301`: 3 / `90.17`, `EC201`: 3 / `82.00`, `ME105`: 2 / `73.25`, `CS405`: 0 / `null`).
  - With `HAVING COUNT(e.enrollment_id) >= 3 AND AVG(e.score) >= 83.00`, only `IT301`, `CS101`, and `CS202` qualify.

---

## 9. How to Execute

### Using H2 Shell (tested on H2 2.3.232)
```powershell
$sql = Get-Content -Raw "Assignment/Assessment 05/assignment5_sql_database.sql"
java -cp "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.3.232\h2-2.3.232.jar" `
  org.h2.tools.Shell -url "jdbc:h2:mem:test_college_db;MODE=MySQL" -user sa -sql $sql
```

### Using MySQL 8.0
```powershell
mysql -u root -p < "Assignment/Assessment 05/assignment5_sql_database.sql"
```
