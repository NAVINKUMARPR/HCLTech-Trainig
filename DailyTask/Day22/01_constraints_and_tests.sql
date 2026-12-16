-- Day 22 (Part 1): Add Constraints to ecommerce_db & Prove Bad Data Is Rejected
USE ecommerce_db;

-- =============================================================================
-- 1. Add Constraints to Yesterday's Tables (Day 21: ecommerce_db)
-- =============================================================================

-- UNIQUE: prevent duplicate customer emails and duplicate category names
ALTER TABLE customers
    ADD CONSTRAINT uq_customers_email UNIQUE (email);

ALTER TABLE categories
    ADD CONSTRAINT uq_categories_name UNIQUE (category_name);

-- CHECK: product price and item quantity/price must be positive
ALTER TABLE products
    ADD CONSTRAINT chk_products_price CHECK (price > 0);

ALTER TABLE order_items
    ADD CONSTRAINT chk_order_items_qty CHECK (quantity > 0),
    ADD CONSTRAINT chk_order_items_price CHECK (unit_price > 0);

-- CHECK + DEFAULT: restrict order status to valid values and default to 'Pending'
ALTER TABLE orders
    ADD CONSTRAINT chk_orders_status
    CHECK (status IN ('Pending', 'Shipped', 'Delivered', 'Cancelled'));

ALTER TABLE orders
    ALTER COLUMN status SET DEFAULT 'Pending';


-- =============================================================================
-- 2. Bad-Data Tests (Each statement below MUST FAIL / be rejected)
-- Run with `mysql --force` if executing the whole file, or run one by one.
-- =============================================================================

-- Test A (NOT NULL): Missing customer_name -> ERROR 1048 (Column cannot be null)
INSERT INTO customers (customer_id, customer_name, city, email)
VALUES (99, NULL, 'Delhi', 'nullname@example.com');

-- Test B (UNIQUE): Duplicate email 'aarav@example.com' -> ERROR 1062 (Duplicate entry)
INSERT INTO customers (customer_id, customer_name, city, email)
VALUES (100, 'Fake Aarav', 'Mumbai', 'aarav@example.com');

-- Test C (UNIQUE): Duplicate category 'Electronics' -> ERROR 1062 (Duplicate entry)
INSERT INTO categories (category_id, category_name)
VALUES (99, 'Electronics');

-- Test D (CHECK): Negative/zero product price -> ERROR 3819 (Check constraint violated)
INSERT INTO products (product_id, product_name, category_id, supplier_id, price)
VALUES (299, 'Broken Item', 1, 101, -500.00);

-- Test E (CHECK): Zero quantity in order_items -> ERROR 3819 (Check constraint violated)
INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price)
VALUES (99, 1001, 201, 0, 1200.00);

-- Test F (CHECK): Invalid order status 'Returned' -> ERROR 3819 (Check constraint violated)
INSERT INTO orders (order_id, customer_id, order_date, status)
VALUES (1099, 1, '2026-02-20', 'Returned');

-- Test G (FOREIGN KEY): Non-existent customer_id 999 -> ERROR 1452 (Foreign key fails)
INSERT INTO orders (order_id, customer_id, order_date, status)
VALUES (1100, 999, '2026-02-20', 'Pending');

-- Test H (DEFAULT): Omitting status uses DEFAULT 'Pending' (This one SUCCEEDS)
INSERT INTO orders (order_id, customer_id, order_date)
VALUES (1007, 5, '2026-02-20');

SELECT order_id, customer_id, order_date, status
FROM orders
WHERE order_id = 1007;

-- Clean up test row 1007
DELETE FROM orders WHERE order_id = 1007;
