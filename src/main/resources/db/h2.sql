-- Clean up existing tables
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS subscriptions;
DROP TABLE IF EXISTS packages;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS users;

-- 1. Table: users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role VARCHAR(50) DEFAULT 'ROLE_USER',
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Table: customers
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100),
    phone VARCHAR(20),
    address VARCHAR(255),
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Table: products
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(19, 2) NOT NULL,
    stock_quantity INT DEFAULT 0,
    image_url VARCHAR(550)
);

-- 4. Table: carts
CREATE TABLE carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT UNIQUE,
    CONSTRAINT fk_cart_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- 5. Table: cart_items
CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT fk_cartitem_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    CONSTRAINT fk_cartitem_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- 6. Table: orders
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    shipping_address VARCHAR(255),
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- 7. Table: order_items
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(19, 2) NOT NULL,
    CONSTRAINT fk_orderitem_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_orderitem_product FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 8. Table: invoices
CREATE TABLE invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT UNIQUE NOT NULL,
    invoice_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(19, 2) NOT NULL,
    tax_amount DECIMAL(19, 2) DEFAULT 0.00,
    CONSTRAINT fk_invoice_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

-- 9. Table: packages
CREATE TABLE packages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(19, 2) NOT NULL,
    duration_days INT NOT NULL
);

-- 10. Table: subscriptions
CREATE TABLE subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    package_id BIGINT NOT NULL,
    start_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(50) DEFAULT 'ACTIVE', -- ACTIVE, EXPIRED, CANCELLED, PENDING
    CONSTRAINT fk_sub_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE,
    CONSTRAINT fk_sub_package FOREIGN KEY (package_id) REFERENCES packages(id)
);

-- 11. Table: payments
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    subscription_id BIGINT,
    amount DECIMAL(19, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL, -- CASH, CREDIT_CARD, BANK_TRANSFER, VNPAY, MOMO
    payment_status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, SUCCESS, FAILED, REFUNDED
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    transaction_id VARCHAR(100),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
    CONSTRAINT fk_payment_sub FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE SET NULL
);

-- ========================================================
-- DỮ LIỆU MẪU CHẠY THỬ (SAMPLE DATA)
-- ========================================================

-- Insert Users
INSERT INTO users (username, password, email, role) VALUES 
('admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd0P1R2sOz32P9fy', 'admin@example.com', 'ROLE_ADMIN'),
('nguyenvana', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd0P1R2sOz32P9fy', 'ana@example.com', 'ROLE_USER');
-- Insert Customer
INSERT INTO customers (full_name, phone, address, user_id) VALUES 
('Nguyễn Văn A', '0987654321', '123 Đường Lê Lợi, Q.1, TP.HCM', 2);

-- Insert Products
INSERT INTO products (name, description, price, stock_quantity, image_url) VALUES 
('Sản phẩm A', 'Mô tả chi tiết sản phẩm A', 150000.00, 100, 'https://via.placeholder.com/150'),
('Sản phẩm B', 'Mô tả chi tiết sản phẩm B', 250000.00, 50, 'https://via.placeholder.com/150');

-- Insert Cart & CartItem
INSERT INTO carts (customer_id) VALUES (1);
INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (1, 1, 2);

-- Insert Packages
INSERT INTO packages (name, description, price, duration_days) VALUES 
('Gói Tiêu Chuẩn 1 Tháng', 'Truy cập đầy đủ tính năng trong 30 ngày', 200000.00, 30),
('Gói VIP 1 Năm', 'Truy cập ưu đãi đặc quyền trong 365 ngày', 1800000.00, 365);

-- Insert Subscription
INSERT INTO subscriptions (customer_id, package_id, start_date, end_date, status) VALUES 
(1, 1, CURRENT_TIMESTAMP, DATEADD('DAY', 30, CURRENT_TIMESTAMP), 'ACTIVE');

-- Insert Order & OrderItem
INSERT INTO orders (customer_id, total_amount, status, shipping_address) VALUES 
(1, 300000.00, 'PROCESSING', '123 Đường Lê Lợi, Q.1, TP.HCM');

INSERT INTO order_items (order_id, product_id, quantity, price) VALUES 
(1, 1, 2, 150000.00);

-- Insert Invoice
INSERT INTO invoices (order_id, total_amount, tax_amount) VALUES 
(1, 300000.00, 30000.00);

-- Insert Payment
INSERT INTO payments (order_id, amount, payment_method, payment_status, transaction_id) VALUES 
(1, 300000.00, 'VNPAY', 'SUCCESS', 'TXN_123456789');