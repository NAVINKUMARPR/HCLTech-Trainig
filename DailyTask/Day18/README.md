# Day 18: Normalisation Workshop (`college_registrations` → 3NF & ER Diagram)

## 📌 Summary
This task takes one messy spreadsheet (`college_registrations`) that mixes **students, courses, faculty, and fees** in a single row and breaks it down step-by-step into clean **3NF tables** with an **ER diagram**.

---

## 📁 Files in This Folder

```text
DailyTask/Day18/
├── college_registrations_unnormalized.csv   # Messy starting spreadsheet (UNF)
├── schema_3nf.sql                           # Clean 3NF SQL tables + sample data
└── README.md                                # Simple step-by-step guide & ER diagram
```

---

## 🪜 Step-by-Step Normalisation

### Step 0 — Starting Table (UNF - Unnormalised Form)
In `college_registrations_unnormalized.csv`, each row tries to store everything at once:

| reg_id | student_id | student_name | department | semester | courses | course_fees | faculty_names | paid_status |
|---|---|---|---|---|---|---|---|---|
| R101 | S01 | Aarav Sharma | CSE | Sem-3 | `CS101;CS102` | `5000;4500` | `Dr. Rao;Prof. Meera` | Paid |
| R102 | S02 | Priya Nair | ECE | Sem-3 | `EC201;CS101` | `4800;5000` | `Dr. Kiran;Dr. Rao` | Paid |

**Why this is bad:**
- **Multiple values in one cell**: Courses, fees, and faculty are jammed together with `;`.
- **Hard to update**: If `Dr. Rao` changes his office room, we have to update every single row he appears in.
- **Cannot add easily**: We cannot save a new course or teacher unless a student registers for it.
- **Data loss on delete**: If we delete registration `R103`, we lose the details of course `ME105` and `Prof. Arjun`.

---

### Step 1 — First Normal Form (1NF): One Value Per Cell
**Rule:** Each cell must hold only **one value** (no lists), and every row needs a unique **Primary Key**.

- Split the `;` lists so **each row has only one course**.
- Together, **`(reg_id, course_id)`** makes each row unique (Primary Key).

**1NF Table:**
```text
(reg_id [PK], course_id [PK], student_id, student_name, student_email, department,
 semester, course_name, course_fee, faculty_id, faculty_name, office_room, total_fee, paid_status)
```

| reg_id | course_id | student_id | student_name | course_fee | faculty_id | faculty_name | paid_status |
|---|---|---|---|---|---|---|---|
| R101 | CS101 | S01 | Aarav Sharma | 5000 | F01 | Dr. Rao | Paid |
| R101 | CS102 | S01 | Aarav Sharma | 4500 | F02 | Prof. Meera | Paid |
| R102 | EC201 | S02 | Priya Nair | 4800 | F03 | Dr. Kiran | Paid |
| R102 | CS101 | S02 | Priya Nair | 5000 | F01 | Dr. Rao | Paid |

**What is still wrong?**
- Student details (`student_name`, `department`, `paid_status`) only care about `reg_id`, **not** `course_id`.
- Course and teacher details (`course_name`, `course_fee`, `faculty_name`) only care about `course_id`, **not** `reg_id`.
- Because columns depend on only **half** of the Primary Key, student info gets repeated for every course.

---

### Step 2 — Second Normal Form (2NF): Remove Half-Key Dependencies
**Rule:** First satisfy 1NF, then make sure every column depends on the **full** Primary Key (split out columns that only belong to one part of the key).

Split the 1NF table into 3 tables:

1. **`registrations_2nf`** (`reg_id` is the PK)
   ```text
   (reg_id [PK], student_id, student_name, student_email, department, semester, reg_date, total_amount, paid_status)
   ```
2. **`courses_2nf`** (`course_id` is the PK)
   ```text
   (course_id [PK], course_name, course_fee, faculty_id, faculty_name, office_room)
   ```
3. **`registration_courses`** (`(reg_id, course_id)` is the PK — connects registrations and courses)
   ```text
   (reg_id [PK, FK], course_id [PK, FK])
   ```

**What is still wrong?**
- In `registrations_2nf`: `student_name`, `student_email`, and `department` actually belong to **`student_id`**, not `reg_id`. (If Aarav registers twice, his name and email still repeat.)
- Fee details (`total_amount`, `paid_status`) also belong in their own **fees** table.
- In `courses_2nf`: `faculty_name` and `office_room` belong to **`faculty_id`**, not `course_id`.

---

### Step 3 — Third Normal Form (3NF): Separate Indirect Details
**Rule:** First satisfy 2NF, then make sure no regular column depends on another regular column. Every column should directly describe **only its own table's Primary Key**.

Move student, faculty, and fee details into their own tables:

1. **`students`** (`student_id` PK) → `(student_id, student_name, student_email, department)`
2. **`faculty`** (`faculty_id` PK) → `(faculty_id, faculty_name, office_room)`
3. **`courses`** (`course_id` PK, `faculty_id` FK) → `(course_id, course_name, course_fee, faculty_id)`
4. **`registrations`** (`reg_id` PK, `student_id` FK) → `(reg_id, student_id, semester, reg_date)`
5. **`registration_courses`** (`(reg_id, course_id)` PK) → `(reg_id, course_id)`
6. **`fees`** (`fee_id` PK, `reg_id` FK) → `(fee_id, reg_id, total_amount, paid_status)`

Now every piece of data lives in **one right place** with no duplicate student, course, or faculty details.

---

## 🗺️ Entity-Relationship (ER) Diagram

### Mermaid Diagram (Shows nicely on GitHub)
```mermaid
erDiagram
    STUDENTS ||--o{ REGISTRATIONS : "makes"
    REGISTRATIONS ||--|{ REGISTRATION_COURSES : "includes"
    COURSES ||--o{ REGISTRATION_COURSES : "chosen in"
    FACULTY ||--o{ COURSES : "teaches"
    REGISTRATIONS ||--|| FEES : "has payment"

    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email
        varchar department
    }

    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar office_room
    }

    COURSES {
        varchar course_id PK
        varchar course_name
        decimal course_fee
        varchar faculty_id FK
    }

    REGISTRATIONS {
        varchar reg_id PK
        varchar student_id FK
        varchar semester
        date reg_date
    }

    REGISTRATION_COURSES {
        varchar reg_id PK,FK
        varchar course_id PK,FK
    }

    FEES {
        varchar fee_id PK
        varchar reg_id FK
        decimal total_amount
        varchar paid_status
    }
```

### Simple Text View
```text
[STUDENTS] 1 ────< N [REGISTRATIONS] 1 ──── 1 [FEES]
                            │ 1
                            │
                            ▼ N
                  [REGISTRATION_COURSES]
                            ▲ N
                            │
                            │ 1
[FACULTY]  1 ────< N   [COURSES]
```

---

## 🧠 Quick Revision Cheat Sheet

| Step | Easy Rule | What Changed |
|---|---|---|
| **1NF** | **One value per cell** (no lists) + Primary Key | Split `"CS101;CS102"` into separate rows |
| **2NF** | **Depend on the full key** (no half-key columns) | Separated `registrations`, `courses`, and `registration_courses` |
| **3NF** | **No indirect links** (move extra groups to their own table) | Created separate `students`, `faculty`, and `fees` tables |

**Easy Way to Remember:**
> *"Every column must describe **the key** (1NF), **the whole key** (2NF), and **nothing but the key** (3NF)."*

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day18
git commit -m "Day 18 - Normalisation Workshop (1NF to 3NF & ER Diagram)"
git push origin main
```
