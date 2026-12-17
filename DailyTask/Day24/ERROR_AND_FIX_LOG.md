# Day 24: Logged AI/Copilot Errors & Corrected Versions

Each requirement was checked against the known-answer dataset in `StreamPipelinesLab.java` and `01_sql_reports.sql`. Below are the errors found and how they were fixed.

---

## 1. Java Stream Pipeline Errors & Fixes

| # | Error Observed | Root Cause | Corrected Version |
|---|---|---|---|
| **Pipeline 1** | `IllegalStateException: Duplicate key Electronics` | Copilot used `Collectors.toMap(Order::category, Order::amount)` without a merge function when multiple orders share a category. | Use `Collectors.groupingBy(Order::category, Collectors.summingDouble(Order::amount))` before sorting entries. |
| **Pipeline 2** | `alice@mail.com` appeared twice (`["alice@mail.com", "alice@mail.com", "dave@mail.com"]`) | Missing `.distinct()`, and `.filter(o -> "DELIVERED".equals(o.status()))` was omitted so `carol@mail.com` (`CANCELLED`) leaked in. | Filter `DELIVERED` first, then `.map(Order::customerEmail).distinct().sorted()`. |
| **Pipeline 3** | Chennai returned `1233.3333333333333` instead of `1233.33` | `Collectors.averagingDouble(...)` produces an unrounded `double`. | Wrap with `Collectors.collectingAndThen(..., avg -> Math.round(avg * 100.0) / 100.0)`. |

---

## 2. SQL Report Errors & Fixes

| # | Error Observed | Root Cause | Corrected Version |
|---|---|---|---|
| **Report 1** | `Cancelled` order (`order_id = 104`, `5000.00`) inflated Electronics revenue | Forgot `WHERE o.status = 'Delivered'`. | Added `WHERE o.status = 'Delivered'` before `GROUP BY p.category`. |
| **Report 2** | `ERROR 1111 (HY000): Invalid use of group function` | Copilot placed `SUM(o.quantity * p.unit_price) >= 2000.00` inside `WHERE` instead of `HAVING`. | Filter row status in `WHERE` and aggregate total in `HAVING SUM(...) >= 2000.00`. |
| **Report 3** | `Desk Lamp` (`0` sales) disappeared from the output | Copilot put `WHERE o.status = 'Delivered'` after `LEFT JOIN`, converting the outer join into an inner join (`NULL` rows dropped). Also `SUM` returned `NULL` instead of `0`. | Move `AND o.status = 'Delivered'` into the `LEFT JOIN ... ON` clause and wrap with `COALESCE(SUM(o.quantity), 0)`. |
