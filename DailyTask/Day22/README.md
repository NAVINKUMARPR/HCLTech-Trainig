# Day 22: Constraints, Composite Index (`EXPLAIN`), Views & Cascading Deletes

## 📌 Summary
Builds on **Day 21's** `ecommerce_db` to practise:
1. Adding **`UNIQUE`**, **`CHECK`**, and **`DEFAULT`** constraints and proving bad data is rejected.
2. Creating a **composite index** and comparing **`EXPLAIN`** before vs. after.
3. Creating a **reporting view** (`vw_category_revenue`).
4. Testing **cascading deletes** (`ON DELETE CASCADE`) safely in a transaction.

---

## 📁 Files

```text
DailyTask/Day22/
├── 01_constraints_and_tests.sql   # Adds constraints + 7 bad-data rejection tests + DEFAULT test
├── 02_index_view_cascade.sql      # Composite index EXPLAIN comparison, view, ON DELETE CASCADE test
└── README.md                      # Quick revision cheat sheet & run commands
```

---

## 🧠 Quick Revise Cheat Sheet

### 1. Constraints Added
| Constraint | Table / Column | What It Prevents / Does |
|---|---|---|
| `NOT NULL` | `customers(customer_name)` | Rejects missing/NULL values |
| `UNIQUE` | `customers(email)`, `categories(category_name)` | Rejects duplicate emails or category names |
| `CHECK` | `products(price > 0)`, `order_items(quantity > 0, unit_price > 0)` | Rejects zero or negative prices/quantities |
| `CHECK` | `orders(status IN (...))` | Allows only `'Pending'`, `'Shipped'`, `'Delivered'`, `'Cancelled'` |
| `DEFAULT` | `orders(status)` | Sets `'Pending'` automatically if `status` is omitted |
| `FOREIGN KEY` | `orders(customer_id)` | Rejects orders for non-existent customers |

### 2. Composite Index & `EXPLAIN`
- **Index**: `CREATE INDEX idx_orders_status_date ON orders (status, order_date);`
- **Leftmost Prefix Rule**: Putting `(status, order_date)` helps queries filtering by `status` alone OR `status` + `order_date`.
- **`EXPLAIN` Before Index**: `type = ALL`, `key = NULL` (full table scan).
- **`EXPLAIN` After Index**: `type = range`, `key = idx_orders_status_date` (uses the composite index).

### 3. Views
- A `VIEW` is a saved SQL query (`CREATE OR REPLACE VIEW vw_category_revenue AS ...`) that acts like a virtual table for reusable reporting.

### 4. Cascading Deletes (`ON DELETE CASCADE`)
- When `order_items.order_id` references `orders(order_id)` with `ON DELETE CASCADE`, deleting an order from `orders` **automatically deletes** its matching child rows in `order_items`.
- Wrap tests in `START TRANSACTION; ... ROLLBACK;` to verify without permanently losing sample rows.

---

## 🛠️ Run in MySQL

Make sure Day 21's database is loaded first:

```powershell
mysql -u root -p < DailyTask/Day21/ecommerce_setup.sql
```

Then run Day 22 (`--force` lets MySQL continue past the intentional bad-data constraint errors so you can see every error message):

```powershell
mysql -u root -p --force < DailyTask/Day22/01_constraints_and_tests.sql
mysql -u root -p < DailyTask/Day22/02_index_view_cascade.sql
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day22
git commit -m "Day 22 - Constraints, Composite Index EXPLAIN, View, and Cascading Deletes"
git push origin main
```
