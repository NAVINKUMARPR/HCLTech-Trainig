-- Day 23 (Part 2): Two-Session Lost Update Demo & Fix with SELECT ... FOR UPDATE
-- Open TWO MySQL terminal windows (Session A and Session B) and run each step in order.

-- =============================================================================
-- PART A: DEMONSTRATE A LOST UPDATE (Without Row Locking)
-- Goal: Alice starts with 5000.00.
--       Session A deposits +1000.00, Session B withdraws -500.00.
--       Correct final balance SHOULD be 5500.00, but without FOR UPDATE it becomes 4500.00!
-- =============================================================================

-- [Setup in Session A] Reset Alice's balance to 5000.00
USE bank_lab_db;
UPDATE accounts SET balance = 5000.00 WHERE account_id = 1;

-- [Step 1 - Session A] Start transaction and read balance (reads 5000.00)
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 1;

-- [Step 2 - Session B] Start transaction and read balance (also reads 5000.00!)
-- USE bank_lab_db;
-- START TRANSACTION;
-- SELECT balance FROM accounts WHERE account_id = 1;

-- [Step 3 - Session A] Calculate new balance in app (5000 + 1000 = 6000) and commit
UPDATE accounts SET balance = 6000.00 WHERE account_id = 1;
COMMIT;

-- [Step 4 - Session B] Calculate from stale read (5000 - 500 = 4500) and commit
-- UPDATE accounts SET balance = 4500.00 WHERE account_id = 1;
-- COMMIT;

-- [Check Result in Either Session] Balance is 4500.00 -> Session A's +1000.00 deposit was LOST!
SELECT account_id, holder_name, balance FROM accounts WHERE account_id = 1;


-- =============================================================================
-- PART B: FIX LOST UPDATE USING SELECT ... FOR UPDATE
-- Goal: SELECT ... FOR UPDATE locks the row until COMMIT/ROLLBACK,
--       forcing Session B to wait and read Session A's committed balance (6000.00).
-- =============================================================================

-- [Setup in Session A] Reset Alice's balance to 5000.00
UPDATE accounts SET balance = 5000.00 WHERE account_id = 1;

-- [Step 1 - Session A] Lock row and read balance (reads 5000.00, acquires exclusive row lock)
START TRANSACTION;
SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE;

-- [Step 2 - Session B] Try to lock the same row (BLOCKS & WAITS until Session A commits!)
-- START TRANSACTION;
-- SELECT balance FROM accounts WHERE account_id = 1 FOR UPDATE;

-- [Step 3 - Session A] Apply +1000.00 deposit and commit (releases lock; balance = 6000.00)
UPDATE accounts SET balance = balance + 1000.00 WHERE account_id = 1;
COMMIT;

-- [Step 4 - Session B] Now unblocked! Sees 6000.00, applies -500.00 withdrawal, and commits
-- UPDATE accounts SET balance = balance - 500.00 WHERE account_id = 1;
-- COMMIT;

-- [Check Result in Either Session] Final balance is 5500.00 -> No lost update!
SELECT account_id, holder_name, balance FROM accounts WHERE account_id = 1;
