-- Day 23 (Part 1): Bank Transfer Lab — COMMIT vs. Forced Failure ROLLBACK
DROP DATABASE IF EXISTS bank_lab_db;
CREATE DATABASE bank_lab_db;
USE bank_lab_db;

-- =============================================================================
-- 1. Setup Accounts & Transfer Log Tables
-- =============================================================================
CREATE TABLE accounts (
    account_id INT PRIMARY KEY,
    holder_name VARCHAR(60) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL,
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0)
);

CREATE TABLE transfer_log (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    from_account INT NOT NULL,
    to_account INT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_from FOREIGN KEY (from_account) REFERENCES accounts(account_id),
    CONSTRAINT fk_log_to FOREIGN KEY (to_account) REFERENCES accounts(account_id)
);

INSERT INTO accounts (account_id, holder_name, balance) VALUES
(1, 'Alice', 5000.00),
(2, 'Bob',   2000.00);

SELECT * FROM accounts;


-- =============================================================================
-- 2. Transfer WITH COMMIT (Alice transfers 1000.00 to Bob)
-- =============================================================================
START TRANSACTION;

UPDATE accounts SET balance = balance - 1000.00 WHERE account_id = 1;
UPDATE accounts SET balance = balance + 1000.00 WHERE account_id = 2;

INSERT INTO transfer_log (from_account, to_account, amount, status)
VALUES (1, 2, 1000.00, 'SUCCESS');

COMMIT;

-- Expected: Alice = 4000.00, Bob = 3000.00
SELECT * FROM accounts;
SELECT * FROM transfer_log;


-- =============================================================================
-- 3. Forced Failure WITH ROLLBACK
-- Note: Run with `mysql --force` if executing the whole script at once,
-- or run line by line in MySQL Workbench / CLI.
-- =============================================================================
START TRANSACTION;

-- Step 1: Debit 1500.00 from Alice (temporarily 2500.00 inside this transaction)
UPDATE accounts SET balance = balance - 1500.00 WHERE account_id = 1;

-- Step 2: Forced failure (invalid receiver account 999 violates fk_log_to -> ERROR 1452)
INSERT INTO transfer_log (from_account, to_account, amount, status)
VALUES (1, 999, 1500.00, 'FAILED');

-- Step 3: Roll back so Alice's debit is completely undone
ROLLBACK;

-- Expected: Alice is still 4000.00 and Bob is still 3000.00
SELECT * FROM accounts;
SELECT * FROM transfer_log;
