-- Day 21: E-Commerce Sample Database Setup (MySQL)

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS employees;

-- 1. Customers
CREATE TABLE customers (
    customer_id   INT PRIMARY KEY,
    customer_name VARCHAR(60) NOT NULL,
    city          VARCHAR(40) NOT NULL,
    email         VARCHAR(80) NOT NULL
);

-- 2. Categories
CREATE TABLE categories (
    category_id   INT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL
);

-- 3. Suppliers
CREATE TABLE suppliers (
    supplier_id   INT PRIMARY KEY,
    supplier_name VARCHAR(60) NOT NULL,
    city          VARCHAR(40) NOT NULL
);

-- 4. Products
CREATE TABLE products (
    product_id   INT PRIMARY KEY,
    product_name VARCHAR(60) NOT NULL,
    category_id  INT NOT NULL,
    supplier_id  INT NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)
);

-- 5. Orders
CREATE TABLE orders (
    order_id    INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date  DATE NOT NULL,
    status      VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

-- 6. Order Items
CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY,
    order_id      INT NOT NULL,
    product_id    INT NOT NULL,
    quantity      INT NOT NULL,
    unit_price    DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 7. Employees (Self-referencing manager_id for Self Join)
CREATE TABLE employees (
    emp_id     INT PRIMARY KEY,
    emp_name   VARCHAR(60) NOT NULL,
    role       VARCHAR(40) NOT NULL,
    manager_id INT NULL,
    FOREIGN KEY (manager_id) REFERENCES employees(emp_id)
);

-- =============================================================================
-- Sample Data
-- =============================================================================

INSERT INTO customers (customer_id, customer_name, city, email) VALUES
(1, 'Aarav Sharma',  'Bengaluru', 'aarav@example.com'),
(2, 'Priya Nair',    'Chennai',   'priya@example.com'),
(3, 'Rohan Mehta',   'Mumbai',    'rohan@example.com'),
(4, 'Sneha Iyer',    'Hyderabad', 'sneha@example.com'),
(5, 'Kabir Verma',   'Delhi',     'kabir@example.com'),   -- No orders
(6, 'Meera Joshi',   'Pune',      'meera@example.com');   -- No orders

INSERT INTO categories (category_id, category_name) VALUES
(1, 'Electronics'),
(2, 'Clothing'),
(3, 'Books'),
(4, 'Home & Kitchen');

INSERT INTO suppliers (supplier_id, supplier_name, city) VALUES
(101, 'TechSource India',   'Bengaluru'),
(102, 'UrbanWear Co.',      'Mumbai'),
(103, 'PageTurner Prints',  'Delhi'),
(104, 'HomeCraft Supplies', 'Chennai'),
(105, 'FreshStock Traders', 'Pune'); -- Supplier with no products yet

INSERT INTO products (product_id, product_name, category_id, supplier_id, price) VALUES
(201, 'Wireless Mouse',    1, 101, 1200.00),
(202, 'Bluetooth Speaker', 1, 101, 3500.00),
(203, 'Laptop Stand',      1, 101, 2200.00),
(204, 'Cotton T-Shirt',    2, 102,  800.00),
(205, 'Denim Jacket',      2, 102, 2500.00),
(206, 'SQL Made Easy',     3, 103,  550.00),
(207, 'Java Handbook',     3, 103,  750.00),
(208, 'Coffee Maker',      4, 104, 4200.00),
(209, 'Ceramic Mug Set',   4, 104,  900.00);

INSERT INTO orders (order_id, customer_id, order_date, status) VALUES
(1001, 1, '2026-01-05', 'Delivered'),
(1002, 2, '2026-01-12', 'Delivered'),
(1003, 1, '2026-01-20', 'Shipped'),
(1004, 3, '2026-02-02', 'Delivered'),
(1005, 4, '2026-02-10', 'Pending'),
(1006, 2, '2026-02-15', 'Cancelled');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity, unit_price) VALUES
(1, 1001, 202, 1, 3500.00), -- Electronics: 3500
(2, 1001, 201, 2, 1200.00), -- Electronics: 2400
(3, 1002, 208, 1, 4200.00), -- Home & Kitchen: 4200
(4, 1002, 209, 2,  900.00), -- Home & Kitchen: 1800
(5, 1003, 204, 3,  800.00), -- Clothing: 2400
(6, 1003, 206, 2,  550.00), -- Books: 1100
(7, 1004, 203, 2, 2200.00), -- Electronics: 4400
(8, 1004, 205, 1, 2500.00), -- Clothing: 2500
(9, 1005, 207, 1,  750.00), -- Books: 750
(10, 1006, 204, 1, 800.00); -- Clothing: 800 (Cancelled order)

INSERT INTO employees (emp_id, emp_name, role, manager_id) VALUES
(1, 'Vikram Rao',    'Operations Director', NULL),
(2, 'Ananya Sen',    'Store Manager',       1),
(3, 'Deepak Nair',   'Warehouse Manager',   1),
(4, 'Ritu Kapoor',   'Sales Executive',     2),
(5, 'Karan Malhotra','Support Executive',   2),
(6, 'Pooja Verma',   'Inventory Analyst',   3);
