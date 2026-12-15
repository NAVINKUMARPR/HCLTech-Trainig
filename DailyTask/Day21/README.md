# Day 21: E-Commerce SQL Reporting Queries

## 📌 Summary
A simple MySQL reporting practice task on a sample e-commerce database (`ecommerce_db`) answering **10 reporting questions** using `JOIN`s, `GROUP BY`, `HAVING`, **Self Join**, and `UNION`.

---

## 📁 Files

```text
DailyTask/Day21/
├── ecommerce_setup.sql     # Creates ecommerce_db, 7 tables, and inserts sample data
├── reporting_queries.sql   # 10 e-commerce reporting SQL queries
└── README.md               # Simple revision notes & run commands
```

---

## 🗂️ Sample Tables (`ecommerce_db`)

| Table | Purpose |
|---|---|
| `customers` | Customer details (includes 2 customers with no orders) |
| `categories` | Product categories (Electronics, Clothing, Books, Home & Kitchen) |
| `suppliers` | Product suppliers (includes 1 supplier with 0 products) |
| `products` | Products linked to a category and supplier |
| `orders` | Customer orders with dates and status |
| `order_items` | Line items (`quantity`, `unit_price`) for each order |
| `employees` | Staff hierarchy with self-referencing `manager_id` |

---

## 🧠 Quick Revise Cheat Sheet

| Concept | When to Use | Pattern |
|---|---|---|
| **Anti-Join (`LEFT JOIN` + `IS NULL`)** | Find rows with no matching record | `FROM customers c LEFT JOIN orders o ON ... WHERE o.order_id IS NULL` |
| **Aggregation (`GROUP BY`)** | Summarize totals per group | `SELECT cat.category_name, SUM(oi.quantity * oi.unit_price) ... GROUP BY ...` |
| **`WHERE` vs `HAVING`** | `WHERE` filters rows *before* grouping; `HAVING` filters groups *after* aggregation | `GROUP BY cat.category_id HAVING avg_order_value > 2500` |
| **Self Join** | Join a table to itself (e.g. employee -> manager) | `FROM employees e LEFT JOIN employees m ON e.manager_id = m.emp_id` |
| **`UNION` vs `UNION ALL`** | Combine rows from two queries (`UNION` removes duplicates, `UNION ALL` keeps all) | `SELECT product_name, 'Product' ... UNION SELECT supplier_name, 'Supplier' ...` |
| **`COALESCE(val, fallback)`** | Replace `NULL` with a readable value or `0` | `COALESCE(m.emp_name, 'Top Manager (None)')` |

---

## 📊 10 Reporting Questions Covered

1. **Customers with no orders** (`LEFT JOIN` + `IS NULL`)
2. **Total revenue per category** (`INNER JOIN` + `SUM` + `GROUP BY`)
3. **Categories with average order value > 2500** (`GROUP BY` + `HAVING`)
4. **Employee–manager pairs** (`SELF JOIN` using `LEFT JOIN`)
5. **Full list of products and suppliers** (`UNION`)
6. **Order summary with customer name and total amount** (`INNER JOIN` + `GROUP BY`)
7. **Total orders and total spend per customer** (`LEFT JOIN` + `COALESCE`)
8. **Top 3 best-selling products by quantity sold** (`ORDER BY` + `LIMIT 3`)
9. **Number of products supplied by each supplier** (`LEFT JOIN` + `COUNT`)
10. **Order count and total amount by order status** (`GROUP BY`)

---

## 🛠️ Run in MySQL

```powershell
mysql -u root -p < DailyTask/Day21/ecommerce_setup.sql
mysql -u root -p < DailyTask/Day21/reporting_queries.sql
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day21
git commit -m "Day 21 - E-Commerce SQL Reporting Queries"
git push origin main
```
