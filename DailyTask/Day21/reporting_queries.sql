-- Day 21: 10 E-Commerce Reporting Queries (MySQL)
USE ecommerce_db;

-- Q1. Customers with no orders (LEFT JOIN + IS NULL)
SELECT c.customer_id, c.customer_name, c.city, c.email
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- Q2. Total revenue per category (excluding Cancelled orders)
SELECT cat.category_name,
       COUNT(DISTINCT o.order_id) AS total_orders,
       SUM(oi.quantity * oi.unit_price) AS total_revenue
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'Cancelled'
GROUP BY cat.category_id, cat.category_name
ORDER BY total_revenue DESC;

-- Q3. Categories with average order value > 2500 (GROUP BY + HAVING)
SELECT cat.category_name,
       ROUND(SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id), 2) AS avg_order_value
FROM categories cat
INNER JOIN products p ON cat.category_id = p.category_id
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'Cancelled'
GROUP BY cat.category_id, cat.category_name
HAVING (SUM(oi.quantity * oi.unit_price) / COUNT(DISTINCT o.order_id)) > 2500
ORDER BY avg_order_value DESC;

-- Q4. Employee-manager pairs (SELF JOIN)
SELECT e.emp_id,
       e.emp_name AS employee_name,
       e.role AS employee_role,
       COALESCE(m.emp_name, 'Top Manager (None)') AS manager_name
FROM employees e
LEFT JOIN employees m ON e.manager_id = m.emp_id
ORDER BY e.emp_id;

-- Q5. Full list of products and suppliers (UNION)
SELECT product_name AS item_name, 'Product' AS item_type
FROM products
UNION
SELECT supplier_name AS item_name, 'Supplier' AS item_type
FROM suppliers
ORDER BY item_type, item_name;

-- Q6. Order summary with customer name and total amount
SELECT o.order_id,
       c.customer_name,
       o.order_date,
       o.status,
       SUM(oi.quantity * oi.unit_price) AS order_total
FROM orders o
INNER JOIN customers c ON o.customer_id = c.customer_id
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY o.order_id, c.customer_name, o.order_date, o.status
ORDER BY o.order_id;

-- Q7. Total orders and total spend per customer (includes customers with 0 orders)
SELECT c.customer_id,
       c.customer_name,
       COUNT(DISTINCT CASE WHEN o.status <> 'Cancelled' THEN o.order_id END) AS completed_orders,
       COALESCE(SUM(CASE WHEN o.status <> 'Cancelled' THEN oi.quantity * oi.unit_price ELSE 0 END), 0) AS total_spend
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
LEFT JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY total_spend DESC, c.customer_id;

-- Q8. Top 3 best-selling products by quantity sold (excluding Cancelled orders)
SELECT p.product_name,
       SUM(oi.quantity) AS total_qty_sold,
       SUM(oi.quantity * oi.unit_price) AS product_revenue
FROM products p
INNER JOIN order_items oi ON p.product_id = oi.product_id
INNER JOIN orders o ON oi.order_id = o.order_id
WHERE o.status <> 'Cancelled'
GROUP BY p.product_id, p.product_name
ORDER BY total_qty_sold DESC, product_revenue DESC
LIMIT 3;

-- Q9. Number of products supplied by each supplier (includes suppliers with 0 products)
SELECT s.supplier_id,
       s.supplier_name,
       s.city,
       COUNT(p.product_id) AS product_count
FROM suppliers s
LEFT JOIN products p ON s.supplier_id = p.supplier_id
GROUP BY s.supplier_id, s.supplier_name, s.city
ORDER BY product_count DESC, s.supplier_name;

-- Q10. Order count and total amount by order status
SELECT o.status,
       COUNT(DISTINCT o.order_id) AS order_count,
       SUM(oi.quantity * oi.unit_price) AS total_amount
FROM orders o
INNER JOIN order_items oi ON o.order_id = oi.order_id
GROUP BY o.status
ORDER BY total_amount DESC;
