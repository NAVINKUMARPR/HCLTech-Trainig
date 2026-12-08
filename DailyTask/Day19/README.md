# Day 19: Normalisation Workshop (Short & Simple)

## 1. Starting Spreadsheet (UNF - Messy Flat Table)
In `college_registrations.csv`, everything is stuffed into one row:

| reg_id | student_id | student_name | courses | faculty_names | fees | paid_status |
|---|---|---|---|---|---|---|
| R1 | S1 | Aarav | `CS101,CS102` | `Dr. Rao,Prof. Meera` | 9500 | Paid |
| R2 | S2 | Priya | `CS101,EC201` | `Dr. Rao,Dr. Kiran` | 9800 | Paid |

**Problem:** Multiple values in one cell + repeated student and teacher names.

---

## 2. Step-by-Step to 3NF

- **1NF (One value per cell):**
  Split `courses` and `faculty_names` so each row has only **one course**.
  Primary Key = `(reg_id, course_id)`.

- **2NF (Depend on the full key):**
  Split columns that depend on only half the key into separate tables:
  - `registrations(reg_id [PK], student_id, student_name, total_fee, paid_status)`
  - `courses(course_id [PK], course_name, course_fee, faculty_id, faculty_name)`
  - `registration_courses(reg_id [PK, FK], course_id [PK, FK])`

- **3NF (No indirect links):**
  Move student and faculty details into their own tables so every column depends **only** on its table's key:
  1. `students(student_id [PK], student_name)`
  2. `faculty(faculty_id [PK], faculty_name)`
  3. `courses(course_id [PK], course_name, course_fee, faculty_id [FK])`
  4. `registrations(reg_id [PK], student_id [FK], total_fee, paid_status)`
  5. `registration_courses(reg_id [PK, FK], course_id [PK, FK])`

---

## 3. ER Diagram

```mermaid
erDiagram
    STUDENTS ||--o{ REGISTRATIONS : "has"
    REGISTRATIONS ||--|{ REGISTRATION_COURSES : "contains"
    COURSES ||--o{ REGISTRATION_COURSES : "in"
    FACULTY ||--o{ COURSES : "teaches"
```

---

## 4. Quick Revise (30 Seconds)
- **1NF:** No lists in a cell.
- **2NF:** Every column depends on the **whole** primary key.
- **3NF:** Move extra groups (`students`, `faculty`) to their own tables.

---

## 5. Push to GitHub
```powershell
git add DailyTask/Day19
git commit -m "Day 19 - Simple Normalisation Workshop to 3NF and ER Diagram"
git push origin main
```
