# Day 24: AI-Assisted Stream Pipelines & SQL Reports Verification

## 📌 Summary
Practises generating **3 Java Stream pipelines** and **3 SQL reports** from written requirements, verifying each against a **known-answer test dataset**, and logging AI/Copilot mistakes alongside their corrected versions.

---

## 📁 Files

```text
DailyTask/Day24/
├── StreamPipelinesLab.java   # 3 Stream pipelines + known-answer self-tests
├── 01_sql_reports.sql        # day24_lab dataset + 3 verified SQL reports
├── ERROR_AND_FIX_LOG.md      # Errors found during verification & corrected versions
└── README.md                 # Simple revision notes & run commands
```

---

## 🧠 Quick Revise Cheat Sheet

### Java Streams Pitfalls
1. **`groupingBy` vs `toMap`**: Use `groupingBy(..., summingDouble(...))` when keys repeat; `toMap` without a merge function throws `IllegalStateException`.
2. **`distinct()` + `filter()` order**: Filter out cancelled/invalid rows *before* mapping, and call `.distinct()` when a customer can have multiple matching orders.
3. **Rounding averages**: Wrap `averagingDouble` with `collectingAndThen(..., v -> Math.round(v * 100.0) / 100.0)` when exact decimal places are expected.

### SQL Report Pitfalls
1. **`WHERE` vs `HAVING`**: Filter raw rows in `WHERE`, filter aggregated values (`SUM`, `COUNT`) in `HAVING`.
2. **`LEFT JOIN` trap**: Filtering the right-hand table in `WHERE` turns a `LEFT JOIN` into an `INNER JOIN` and hides zero-match rows — put right-table conditions inside `LEFT JOIN ... ON`.
3. **`NULL` aggregates**: Use `COALESCE(SUM(...), 0)` so unsold items show `0` instead of `NULL`.

---

## 🛠️ How to Run

### 1. Run & Verify Java Stream Pipelines
```powershell
cd "d:\HCLTech\DailyTask\Day24"
javac StreamPipelinesLab.java
java StreamPipelinesLab
```
*(Delete the compiled `.class` files before pushing if you only want source files in Git.)*

### 2. Run SQL Reports in MySQL
```powershell
mysql -u root -p < DailyTask/Day24/01_sql_reports.sql
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day24
git commit -m "Add Day 24 - Stream Pipelines, SQL Reports, Verification & Fix Log"
git push origin main
```
