# Schema Diagram — Student, Course & Enrollment (`test_college_db`)

## 1. Entity-Relationship (ER) Diagram (Mermaid)

```mermaid
erDiagram
    STUDENT {
        INT student_id PK "Primary Key"
        VARCHAR student_name "NOT NULL"
        VARCHAR email UK "NOT NULL, UNIQUE"
        VARCHAR department "NOT NULL"
        DATE admission_date "NOT NULL"
        DECIMAL gpa "CHECK (0.00 - 10.00)"
    }

    COURSE {
        INT course_id PK "Primary Key"
        VARCHAR course_code UK "NOT NULL, UNIQUE"
        VARCHAR course_name "NOT NULL"
        VARCHAR department "NOT NULL"
        INT credits "CHECK (1 - 6)"
        DECIMAL course_fee "CHECK (> 0)"
    }

    ENROLLMENT {
        INT enrollment_id PK "Primary Key"
        INT student_id FK "REFERENCES student(student_id)"
        INT course_id FK "REFERENCES course(course_id)"
        DATE enrollment_date "NOT NULL"
        DECIMAL score "CHECK (0.00 - 100.00)"
        VARCHAR grade "NULLable (A+, A, B+, B...)"
        VARCHAR status "ENROLLED | COMPLETED | DROPPED"
    }

    STUDENT ||--o{ ENROLLMENT : "enrolls via (1:N)"
    COURSE  ||--o{ ENROLLMENT : "receives (1:N)"
```

---

## 2. Relational Schema Diagram (ASCII)

```text
+----------------------------------+          +---------------------------------------+          +----------------------------------+
|             student              |          |              enrollment               |          |              course              |
+----------------------------------+          +---------------------------------------+          +----------------------------------+
| PK  student_id      INT          |<---+     | PK  enrollment_id    INT              |     +--->| PK  course_id      INT           |
|     student_name    VARCHAR(100) |    |     | FK  student_id       INT  (NOT NULL)  |-----+    | UK  course_code    VARCHAR(20)   |
| UK  email           VARCHAR(120) |    +-----| FK  course_id        INT  (NOT NULL)  |          |     course_name    VARCHAR(100)  |
|     department      VARCHAR(60)  |          |     enrollment_date  DATE             |          |     department     VARCHAR(60)   |
|     admission_date  DATE         |          |     score            DECIMAL(5,2)     |          |     credits        INT           |
|     gpa             DECIMAL(3,2) |          |     grade            VARCHAR(2)       |          |     course_fee     DECIMAL(10,2) |
+----------------------------------+          |     status           VARCHAR(20)      |          +----------------------------------+
                                              | UK  uq_student_course (student_id,    |
                                              |                        course_id)     |
                                              +---------------------------------------+
```

---

## 3. Relationship & Constraint Summary

| Relationship / Constraint | Type | Definition | Purpose |
|---|---|---|---|
| `student.student_id` | Primary Key | `PRIMARY KEY` | Uniquely identifies each student |
| `course.course_id` | Primary Key | `PRIMARY KEY` | Uniquely identifies each course |
| `enrollment.enrollment_id` | Primary Key | `PRIMARY KEY` | Uniquely identifies each enrollment record |
| `fk_enrollment_student` | Foreign Key | `enrollment(student_id) -> student(student_id)` | Prevents enrolling non-existent students (`ON DELETE RESTRICT ON UPDATE CASCADE`) |
| `fk_enrollment_course` | Foreign Key | `enrollment(course_id) -> course(course_id)` | Prevents enrolling in non-existent courses (`ON DELETE RESTRICT ON UPDATE CASCADE`) |
| `uq_student_course` | Composite Unique | `UNIQUE (student_id, course_id)` | Prevents duplicate enrollment of the same student in the same course |
| `idx_enrollment_student`, `idx_enrollment_course` | Indexes | Secondary B-Tree Indexes | Accelerates `JOIN`, `WHERE`, and `GROUP BY` lookups on foreign keys |
