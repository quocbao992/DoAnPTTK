USE webgym;
GO

CREATE TABLE user_accounts (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    password_hash NVARCHAR(100) NOT NULL,
    full_name NVARCHAR(120) NOT NULL,
    email NVARCHAR(120) NULL UNIQUE,
    phone NVARCHAR(20) NULL,
    role NVARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','SALES','CUSTOMER','WAREHOUSE')),
    enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL
);

CREATE TABLE customer_profiles (
    user_id BIGINT PRIMARY KEY REFERENCES user_accounts(id),
    date_of_birth DATE NULL,
    gender NVARCHAR(20) NULL CHECK (gender IN ('MALE','FEMALE','OTHER')),
    address NVARCHAR(500) NULL,
    avatar_url NVARCHAR(500) NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL
);

CREATE TABLE products (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    sku NVARCHAR(30) NOT NULL UNIQUE,
    name NVARCHAR(150) NOT NULL,
    description NVARCHAR(1000) NULL,
    image_url NVARCHAR(500) NULL,
    category NVARCHAR(80) NOT NULL,
    price DECIMAL(15,2) NOT NULL CHECK (price >= 0),
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    active BIT NOT NULL DEFAULT 1,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_products_catalog ON products(active, category, price);

CREATE TABLE gym_packages (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(30) NOT NULL UNIQUE,
    name NVARCHAR(150) NOT NULL,
    description NVARCHAR(1000) NULL,
    duration_days INT NOT NULL,
    price DECIMAL(15,2) NOT NULL CHECK (price >= 0),
    active BIT NOT NULL DEFAULT 1
);

CREATE TABLE customer_orders (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    code NVARCHAR(40) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL REFERENCES user_accounts(id),
    status NVARCHAR(20) NOT NULL CHECK (status IN ('PENDING','APPROVED','CANCELLED')),
    total DECIMAL(15,2) NOT NULL,
    payment_method NVARCHAR(30) NOT NULL CHECK (payment_method IN ('CASH','BANK_TRANSFER','CARD')),
    created_at DATETIME2 NOT NULL,
    approved_at DATETIME2 NULL,
    cancelled_at DATETIME2 NULL,
    cancel_reason NVARCHAR(500) NULL,
    sales_staff_id BIGINT NULL REFERENCES user_accounts(id),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_orders_customer_created ON customer_orders(customer_id, created_at DESC);
CREATE INDEX ix_orders_status_created ON customer_orders(status, created_at DESC);
CREATE INDEX ix_orders_staff_approved ON customer_orders(sales_staff_id, approved_at DESC);

CREATE TABLE order_items (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES customer_orders(id),
    item_type NVARCHAR(20) NOT NULL CHECK (item_type IN ('PRODUCT','PACKAGE')),
    product_id BIGINT NULL REFERENCES products(id),
    gym_package_id BIGINT NULL REFERENCES gym_packages(id),
    item_name_snapshot NVARCHAR(150) NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    subtotal DECIMAL(15,2) NOT NULL,
    CONSTRAINT ck_order_items_reference CHECK (
        (item_type = 'PRODUCT' AND product_id IS NOT NULL AND gym_package_id IS NULL) OR
        (item_type = 'PACKAGE' AND product_id IS NULL AND gym_package_id IS NOT NULL)
    )
);
CREATE INDEX ix_order_items_order ON order_items(order_id);

CREATE TABLE payments (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES customer_orders(id),
    amount DECIMAL(15,2) NOT NULL CHECK (amount >= 0),
    payment_method NVARCHAR(30) NOT NULL CHECK (payment_method IN ('CASH','BANK_TRANSFER','CARD')),
    payment_status NVARCHAR(20) NOT NULL CHECK (payment_status IN ('PENDING','SUCCESS','FAILED','CANCELLED','REFUNDED')),
    transaction_code NVARCHAR(50) NOT NULL UNIQUE,
    paid_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX ix_payments_order_status ON payments(order_id, payment_status);
CREATE INDEX ix_payments_created_at ON payments(created_at DESC);

CREATE TABLE subscriptions (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES user_accounts(id),
    gym_package_id BIGINT NOT NULL REFERENCES gym_packages(id),
    order_item_id BIGINT NOT NULL UNIQUE REFERENCES order_items(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status NVARCHAR(20) NOT NULL CHECK (status IN ('PENDING','ACTIVE','PAUSED','EXPIRED','CANCELLED')),
    created_at DATETIME2 NOT NULL,
    updated_at DATETIME2 NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT ck_subscriptions_dates CHECK (end_date >= start_date)
);
CREATE INDEX ix_subscriptions_customer_status ON subscriptions(customer_id, status);
CREATE INDEX ix_subscriptions_status_end ON subscriptions(status, end_date);

CREATE TABLE invoices (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    invoice_number NVARCHAR(40) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL UNIQUE REFERENCES customer_orders(id),
    issued_at DATETIME2 NOT NULL,
    total DECIMAL(15,2) NOT NULL,
    status NVARCHAR(20) NOT NULL CHECK (status IN ('ISSUED','VOID'))
);
CREATE INDEX ix_invoices_issued_at ON invoices(issued_at DESC);
GO
