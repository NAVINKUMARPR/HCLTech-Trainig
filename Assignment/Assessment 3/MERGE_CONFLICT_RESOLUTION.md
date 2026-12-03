# Merge Conflict Creation and Resolution Documentation

## 1. Conflict Setup (Two Diverging Branches)
Starting from commit `7a5187a` on `main`, two separate feature branches were created that both modified the `academicStanding()` method in `src/main/java/com/hcl/studentrecord/Student.java`:

- **Branch 1 (`feature/honors-threshold`, commit `6ba66b3`)**:
  Raised the Distinction cutoff to `9.0` and introduced a `7.5` `"Merit"` tier:
  ```java
  if (gpa >= 9.0) return "Distinction";
  if (gpa >= 7.5) return "Merit";
  if (gpa >= 5.0) return "Good Standing";
  return "Academic Probation";
  ```

- **Branch 2 (`feature/grading-labels`, commit `aa73aaf`)**:
  Rewrote the return strings to descriptive degree-class labels on the same lines:
  ```java
  if (gpa >= 8.5) return "First Class with Distinction";
  if (gpa >= 7.0) return "First Class";
  if (gpa >= 5.0) return "Pass";
  return "Needs Improvement";
  ```

---

## 2. Triggering the Conflict
First, `feature/honors-threshold` was merged into `main` (`43ada2c`). Then, merging `feature/grading-labels` into `main` produced a content conflict because both branches edited the exact same lines in `Student.java`:

```text
$ git merge feature/grading-labels
Auto-merging src/main/java/com/hcl/studentrecord/Student.java
CONFLICT (content): Merge conflict in src/main/java/com/hcl/studentrecord/Student.java
Automatic merge failed; fix conflicts and then commit the result.
```

Inspecting `git diff` showed the conflict markers inserted by Git:

```java
<<<<<<< HEAD
        if (gpa >= 9.0) return "Distinction";
        if (gpa >= 7.5) return "Merit";
        if (gpa >= 5.0) return "Good Standing";
        return "Academic Probation";
=======
        if (gpa >= 8.5) return "First Class with Distinction";
        if (gpa >= 7.0) return "First Class";
        if (gpa >= 5.0) return "Pass";
        return "Needs Improvement";
>>>>>>> feature/grading-labels
```

---

## 3. Resolution Strategy
Instead of blindly accepting `ours` or `theirs`, both teams' requirements were combined:
- Keep the stricter GPA thresholds (`9.0` / `7.5` / `5.0`) from `feature/honors-threshold`.
- Adopt the descriptive academic standing labels from `feature/grading-labels` while preserving `"Good Standing"` and `"Academic Probation"`.

Final resolved `academicStanding()` method in `Student.java`:
```java
    public String academicStanding() {
        if (gpa >= 9.0) return "First Class with Distinction";
        if (gpa >= 7.5) return "First Class with Merit";
        if (gpa >= 5.0) return "Good Standing";
        return "Academic Probation";
    }
```

---

## 4. Verification & Commit
1. Built and ran the application to ensure zero compilation or runtime errors:
   ```text
   $ mvn clean compile exec:java -q
   === Student Record Management System ===
   ID       | Name               | Department       | GPA  | Standing
   ---------+--------------------+------------------+------+------------------
   S101     | Aarav Sharma       | Computer Science | 9.10 | First Class with Distinction
   S102     | Priya Nair         | Electronics      | 8.40 | First Class with Merit
   S103     | Rohan Verma        | Mechanical       | 6.75 | Good Standing
   S104     | Sneha Iyer         | Computer Science | 9.45 | First Class with Distinction
   ```
2. Marked the conflict as resolved and completed the merge commit (`1a7cbbe`):
   ```powershell
   git add src/main/java/com/hcl/studentrecord/Student.java
   git commit -m "Resolve merge conflict between honors-threshold and grading-labels in Student.java"
   ```
