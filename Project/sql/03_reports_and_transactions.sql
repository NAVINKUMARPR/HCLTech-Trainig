-- =============================================================================
-- Manuflow SQL Reporting & Transaction Practice Queries (PostgreSQL 16)
-- =============================================================================

-- 1. Filtering & Sorting (Day 20): Active orders sorted by due date
SELECT customer_order_id, customer_reference, ordered_quantity, due_date, status
FROM customer_order
WHERE status IN ('PENDING', 'PLANNED', 'IN_PROGRESS')
ORDER BY due_date ASC;

-- 2. JOIN + GROUP BY + HAVING (Day 21): Machines with total produced >= 50 units
SELECT m.machine_code,
       m.machine_name,
       COUNT(pe.production_entry_id) AS entries_count,
       SUM(pe.produced_quantity)     AS total_produced
FROM machine m
INNER JOIN production_entry pe ON m.machine_id = pe.machine_id
GROUP BY m.machine_id, m.machine_code, m.machine_name
HAVING SUM(pe.produced_quantity) >= 50
ORDER BY total_produced DESC;

-- 3. LEFT JOIN (Day 21): All products including products with zero customer orders
SELECT p.product_code,
       p.product_name,
       COUNT(co.customer_order_id)           AS total_orders,
       COALESCE(SUM(co.ordered_quantity), 0) AS total_ordered_qty
FROM product p
LEFT JOIN customer_order co ON p.product_id = co.product_id
GROUP BY p.product_id, p.product_code, p.product_name;

-- 4. EXPLAIN with composite index (Day 22)
EXPLAIN
SELECT customer_order_id, customer_reference, status, due_date
FROM customer_order
WHERE status = 'PLANNED' AND due_date >= '2026-12-01';

-- 5. Querying the Reporting Views (Day 22)
SELECT * FROM vw_order_progress;
SELECT * FROM vw_machine_production_summary;

-- 6. Safe Transaction with SELECT ... FOR UPDATE (Day 23)
BEGIN;
SELECT production_order_id, planned_quantity, approved_overrun_quantity
FROM production_order
WHERE production_order_id = 1
FOR UPDATE;
COMMIT;
