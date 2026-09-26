USE webgym;
GO

IF OBJECT_ID(N'dbo.customer_profiles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customer_profiles (
        user_id BIGINT NOT NULL PRIMARY KEY REFERENCES dbo.user_accounts(id),
        date_of_birth DATE NULL,
        gender NVARCHAR(20) NULL,
        address NVARCHAR(500) NULL,
        avatar_url NVARCHAR(500) NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        CONSTRAINT ck_customer_profiles_gender CHECK (gender IS NULL OR gender IN ('MALE','FEMALE','OTHER'))
    );
END;
GO

IF OBJECT_ID(N'dbo.payments', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.payments (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        order_id BIGINT NOT NULL REFERENCES dbo.customer_orders(id),
        amount DECIMAL(15,2) NOT NULL,
        payment_method NVARCHAR(30) NOT NULL,
        payment_status NVARCHAR(20) NOT NULL,
        transaction_code NVARCHAR(50) NOT NULL UNIQUE,
        paid_at DATETIME2 NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        version BIGINT NOT NULL DEFAULT 0,
        CONSTRAINT ck_payments_amount CHECK (amount >= 0),
        CONSTRAINT ck_payments_method CHECK (payment_method IN ('CASH','BANK_TRANSFER','CARD')),
        CONSTRAINT ck_payments_status CHECK (payment_status IN ('PENDING','SUCCESS','FAILED','CANCELLED','REFUNDED'))
    );
END;
GO

IF OBJECT_ID(N'dbo.subscriptions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.subscriptions (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        customer_id BIGINT NOT NULL REFERENCES dbo.user_accounts(id),
        gym_package_id BIGINT NOT NULL REFERENCES dbo.gym_packages(id),
        order_item_id BIGINT NOT NULL UNIQUE REFERENCES dbo.order_items(id),
        start_date DATE NOT NULL,
        end_date DATE NOT NULL,
        status NVARCHAR(20) NOT NULL,
        created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        updated_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME(),
        version BIGINT NOT NULL DEFAULT 0,
        CONSTRAINT ck_subscriptions_status CHECK (status IN ('PENDING','ACTIVE','PAUSED','EXPIRED','CANCELLED')),
        CONSTRAINT ck_subscriptions_dates CHECK (end_date >= start_date)
    );
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_products_catalog' AND object_id = OBJECT_ID(N'dbo.products'))
    CREATE INDEX ix_products_catalog ON dbo.products(active, category, price);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_orders_customer_created' AND object_id = OBJECT_ID(N'dbo.customer_orders'))
    CREATE INDEX ix_orders_customer_created ON dbo.customer_orders(customer_id, created_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_orders_status_created' AND object_id = OBJECT_ID(N'dbo.customer_orders'))
    CREATE INDEX ix_orders_status_created ON dbo.customer_orders(status, created_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_orders_staff_approved' AND object_id = OBJECT_ID(N'dbo.customer_orders'))
    CREATE INDEX ix_orders_staff_approved ON dbo.customer_orders(sales_staff_id, approved_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_order_items_order' AND object_id = OBJECT_ID(N'dbo.order_items'))
    CREATE INDEX ix_order_items_order ON dbo.order_items(order_id);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_invoices_issued_at' AND object_id = OBJECT_ID(N'dbo.invoices'))
    CREATE INDEX ix_invoices_issued_at ON dbo.invoices(issued_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_payments_order_status' AND object_id = OBJECT_ID(N'dbo.payments'))
    CREATE INDEX ix_payments_order_status ON dbo.payments(order_id, payment_status);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_payments_created_at' AND object_id = OBJECT_ID(N'dbo.payments'))
    CREATE INDEX ix_payments_created_at ON dbo.payments(created_at DESC);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_subscriptions_customer_status' AND object_id = OBJECT_ID(N'dbo.subscriptions'))
    CREATE INDEX ix_subscriptions_customer_status ON dbo.subscriptions(customer_id, status);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_subscriptions_status_end' AND object_id = OBJECT_ID(N'dbo.subscriptions'))
    CREATE INDEX ix_subscriptions_status_end ON dbo.subscriptions(status, end_date);
GO


