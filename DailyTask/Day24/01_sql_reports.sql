-- Day 24: 3 SQL Reports with Known-Answer Test Dataset
DROP DATABASE IF EXISTS day24_lab;
CREATE DATABASE day24_lab;
USE day24_lab;

-- =============================================================================
-- 1. Known-Answer Test Dataset
-- =============================================================================
CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(60) NOT NULL,
    category VARCHAR(40) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_name VARCHAR(60) NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

INSERT INTO products VALUES
(1, 'Laptop',     'Electronics', 1000.00),
(2, 'Mouse',      'Electronics',  200.00),
(3, 'Java Book',  'Books',        500.00),
(4, 'Desk Lamp',  'Home',         300.00); -- Unsold product (for Report 3 test)

INSERT INTO orders VALUES
(101, 'Alice', 1, 2, 'Delivered'), -- 2000.00
(102, 'Alice', 3, 2, 'Delivered'), -- 1000.00 (Alice total Delivered = 3000.00)
(103, 'Bob',   2, 3, 'Delivered'), --  600.00 (Bob total Delivered = 600.00)
(104, 'Carol', 1, 5, 'Cancelled'), -- ignored in Delivered reports
(105, 'Dave',  3, 4, 'Delivered'); -- 2000.00 (Dave total Delivered = 2000.00)


-- =============================================================================
-- Report 1: Delivered Revenue & Order Count per Category (sorted DESC)
-- Known Answer:
--   Books       | 2 orders | 3000.00
--   Electronics | 2 orders | 2600.00
-- =============================================================================
SELECT
    p.category,
    COUNT(o.order_id) AS delivered_orders,
    SUM(o.quantity * p.unit_price) AS total_revenue
FROM orders o
JOIN products p ON p.product_id = o.product_id
WHERE o.status = 'Delivered'
GROUP BY p.category
ORDER BY total_revenue DESC;


-- =============================================================================
-- Report 2: Customers with Total Delivered Spend >= 2000.00 (HAVING filter)
-- Known Answer:
--   Alice | 3000.00
--   Dave  | 2000.00
-- =============================================================================
SELECT
    o.customer_name,
    SUM(o.quantity * p.unit_price) AS total_spent
FROM orders o
JOIN products p ON p.product_id = o.product_id
WHERE o.status = 'Delivered'
GROUP BY o.customer_name
HAVING SUM(o.quantity * p.unit_price) >= 2000.00
ORDER BY total_spent DESC;


-- =============================================================================
-- Report 3: All Products & Delivered Units Sold (including 0 for unsold items)
-- Known Answer:
--   Java Book | Books       | 6
--   Mouse     | Electronics | 3
--   Laptop    | Electronics | 2
--   Desk Lamp | Home        | 0
-- =============================================================================
SELECT
    p.product_name,
    p.category,
    COALESCE(SUM(o.quantity), 0) AS units_sold
FROM products p
LEFT JOIN orders o
    ON o.product_id = p.product_id
   AND o.status = 'Delivered'
GROUP BY p.product_id, p.product_name, p.category
ORDER BY units_sold DESC, p.product_name ASC;
