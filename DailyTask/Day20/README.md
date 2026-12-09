# Day 20: MySQL Filtering, Sorting & Safe Transactions

## 📌 Summary
A simple MySQL practice task using `departments` (5 rows) and `employees` (30 rows) to practise **12 `SELECT` filtering/sorting queries** and **safe updates inside a transaction**.

---

## 📁 Files

```text
DailyTask/Day20/
├── company_setup.sql              # Creates company_db, tables, and inserts 30 employees
├── queries_and_transactions.sql   # 12 filtering/sorting queries + ROLLBACK/COMMIT practice
└── README.md                      # Quick revision guide
```

---

## 🧠 Quick Revise Cheat Sheet

| Clause / Command | What It Does | Example |
|---|---|---|
| `BETWEEN a AND b` | Range check (inclusive) | `WHERE salary BETWEEN 50000 AND 80000` |
| `LIKE 'A%'` | Pattern match (`%` = any chars) | `WHERE emp_name LIKE 'A%'` |
| `IN (...)` | Matches any value in a list | `WHERE dept_id IN (10, 30)` |
| `IS NULL` | Finds empty/missing values | `WHERE email IS NULL` |
| `ORDER BY ... LIMIT` | Sorts and limits rows | `ORDER BY salary DESC LIMIT 5` |
| `DISTINCT` | Removes duplicate values | `SELECT DISTINCT job_title` |

### Safe Update Pattern (4 Steps)
1. **`START TRANSACTION;`** — begin a safe test block.
2. **`SELECT ... WHERE ...;`** — preview the exact rows before changing them.
3. **`UPDATE ... WHERE ...;`** — always include a `WHERE` clause (never update blindly).
4. **`ROLLBACK;`** to undo if wrong, or **`COMMIT;`** to save if right.

---

## 🛠️ Run in MySQL

```powershell
mysql -u root -p < DailyTask/Day20/company_setup.sql
mysql -u root -p < DailyTask/Day20/queries_and_transactions.sql
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day20
git commit -m "Day 20 - MySQL Filtering, Sorting, and Safe Transactions"
git push origin main
```
