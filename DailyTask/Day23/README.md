# Day 23: Bank Transfer Lab (`COMMIT`, `ROLLBACK`, Lost Update & `SELECT ... FOR UPDATE`)

## 📌 Summary
Practises MySQL **transactions** and **concurrency control** using a simple `bank_lab_db` database:
1. Transferring money between accounts safely with **`COMMIT`**.
2. Handling a forced failure mid-transfer using **`ROLLBACK`** so partial changes are undone.
3. Reproducing a **Lost Update** across two MySQL sessions.
4. Fixing the Lost Update with pessimistic row locking (**`SELECT ... FOR UPDATE`**).

---

## 📁 Files

```text
DailyTask/Day23/
├── 01_bank_transfer_commit_rollback.sql   # Setup bank_lab_db + COMMIT transfer + forced-failure ROLLBACK
├── 02_lost_update_demo_and_fix.sql        # Two-session Lost Update demo & SELECT ... FOR UPDATE fix
└── README.md                              # Simple revision notes & run commands
```

---

## 🧠 Quick Revise Cheat Sheet

### 1. Transactions (`COMMIT` & `ROLLBACK`)
- **Atomicity ("All or Nothing")**: A bank transfer has two steps (debit sender + credit receiver). Either **both** succeed (`COMMIT`) or **neither** is saved (`ROLLBACK`).
- **`START TRANSACTION;`**: Begins a transaction (changes are temporary to your session until committed).
- **`COMMIT;`**: Permanently saves all changes in the transaction.
- **`ROLLBACK;`**: Undoes all changes since `START TRANSACTION` when any step fails.

### 2. What Is a Lost Update?
When two sessions read the **same row** at the same time (`5000.00`) and both write back updates based on their stale reads:
- **Session A** reads `5000`, adds `1000` → writes `6000` (`COMMIT`).
- **Session B** read `5000` earlier, subtracts `500` → writes `4500` (`COMMIT`).
- **Result**: `4500.00` instead of `5500.00` — Session A's update is **lost**.

### 3. How `SELECT ... FOR UPDATE` Fixes It
- `SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE;` places an **exclusive row lock** on that row inside a transaction.
- **Session B** trying to run `SELECT ... FOR UPDATE` on the same row **waits (blocks)** until **Session A** finishes with `COMMIT` or `ROLLBACK`.
- Once Session A commits `6000.00`, Session B wakes up, sees `6000.00`, subtracts `500.00`, and commits **`5500.00`**.

---

## 🛠️ How to Run

### Part 1: `COMMIT` and `ROLLBACK`
Use `--force` so MySQL continues past the intentional foreign-key error to execute `ROLLBACK`:
```powershell
mysql -u root -p --force < DailyTask/Day23/01_bank_transfer_commit_rollback.sql
```

### Part 2: Two-Session Lost Update & `SELECT ... FOR UPDATE`
Open **two** PowerShell terminals, connect both to MySQL (`mysql -u root -p`), and follow the `[Step 1]`–`[Step 4]` blocks in `02_lost_update_demo_and_fix.sql` side by side.

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day23
git commit -m "Add Day 23 - Bank Transfer Lab (COMMIT, ROLLBACK, Lost Update & FOR UPDATE)"
git push origin main
```
