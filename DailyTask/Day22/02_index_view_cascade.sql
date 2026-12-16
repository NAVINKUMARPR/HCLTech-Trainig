-- Day 22 (Part 2): Composite Index (EXPLAIN), Reporting View, and Cascading Deletes
USE ecommerce_db;

-- =============================================================================
-- 1. Composite Index & EXPLAIN Comparison (Before vs After)
-- =============================================================================

-- BEFORE index: Expect type = ALL, key = NULL (full table scan)
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'Delivered'
  AND order_date >= '2026-01-10';

-- Create composite index on (status, order_date)
CREATE INDEX idx_orders_status_date
    ON orders (status, order_date);

-- AFTER index: Expect type = range, key = idx_orders_status_date
EXPLAIN
SELECT order_id, customer_id, order_date, status
FROM orders
WHERE status = 'Delivered'
  AND order_date >= '2026-01-10';


-- =============================================================================
-- 2. Reporting View (Category Revenue Summary, excluding Cancelled orders)
-- =============================================================================

CREATE OR REPLACE VIEW vw_category_revenue AS
SELECT cat.category_id,
       cat.category_name,
       COUNT(DISTINCT o.order_id) AS total_orders,
       SUM(oi.quantity) AS total_units_sold,
       SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'Cancelled'
GROUP BY cat.category_id, cat.category_name;

-- Query the reporting view directly
SELECT category_name, total_orders, total_units_sold, total_revenue
FROM vw_category_revenue
ORDER BY total_revenue DESC;


-- =============================================================================
-- 3. Cascading Deletes (ON DELETE CASCADE)
-- =============================================================================

-- Replace existing FK on order_items(order_id) with ON DELETE CASCADE
-- (Day 21's unnamed FK on order_items is named order_items_ibfk_1 by MySQL;
--  check `SHOW CREATE TABLE order_items;` if your FK name differs.)
ALTER TABLE order_items
    DROP FOREIGN KEY order_items_ibfk_1;

ALTER TABLE order_items
    ADD CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE;

-- Test cascading delete safely inside a transaction
START TRANSACTION;

-- Before delete: order 1006 exists in orders and has 1 child row in order_items
SELECT * FROM orders WHERE order_id = 1006;
SELECT * FROM order_items WHERE order_id = 1006;

-- Delete parent order 1006 -> automatically deletes its child row(s) in order_items
DELETE FROM orders WHERE order_id = 1006;

-- After delete: both return 0 rows
SELECT * FROM orders WHERE order_id = 1006;
SELECT * FROM order_items WHERE order_id = 1006;

-- Undo test delete so sample data stays intact (change to COMMIT to keep deleted)
ROLLBACK;
