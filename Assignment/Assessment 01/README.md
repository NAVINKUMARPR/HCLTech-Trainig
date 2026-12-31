# Assignment 1: Student Evaluation Pipeline (`Predicate`, `Function`, `Consumer`)

## 📌 Requirements Covered
1. **Student Model & Collection**: Immutable `Student` record (`id`, `name`, `marks`) with validation, stored in an unmodifiable collection of **12 students** (`>= 10` required).
2. **Functional Pipeline**:
   - **`Predicate<Student>`**: Filters students scoring `>= 50` (plus `.and(...)` for distinction `>= 75` and `.negate()` for `< 50`).
   - **`Function<Student, String>`**: Formats each `Student` into an aligned display row (plus `.andThen(...)` chaining).
   - **`Consumer<String>`**: Prints each formatted string via `System.out::println`.

---

## 📁 Project Structure

```text
Assignment/Assessment 01/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/assessment1/
    ├── Student.java                 # Validated record + grade() helper
    ├── StudentRepository.java       # Unmodifiable collection of 12 sample students
    ├── StudentProcessor.java        # Single-pass stream pipeline & reusable factories
    └── StudentAssessmentApp.java    # Main runner demonstrating Predicate, Function, Consumer
```

---

## ⚙️ Design & Efficiency Highlights
- **Immutable Data Model (`record`)**: Compact constructor validates non-blank ID/name and marks within `0.0 - 100.0` at construction time.
- **Zero Intermediate Allocations**: `StudentProcessor.runPipeline` streams `filter -> (optional sort) -> map -> forEach` in a single pass instead of creating temporary filtered/mapped lists.
- **Filter Before Sort**: `processSorted` filters matching students *before* sorting (`O(k log k)` instead of `O(n log n)`).
- **Composable Functional Blocks**: Exposes reusable factories (`scoredAtLeast`, `toDisplayRow`) and demonstrates `.and()`, `.negate()`, and `.andThen()`.

---

## 🛠️ Build & Run

From `Assignment/Assessment 01`:

```powershell
mvn clean compile exec:java
```
