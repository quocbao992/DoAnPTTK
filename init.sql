

USE master;
GO


IF DB_ID(N'DoAn') IS NULL
BEGIN
    CREATE DATABASE DoAn COLLATE Vietnamese_CI_AS;
    PRINT N'Đã tạo database DoAn thành công.';
END
GO

USE DoAn;
GO

IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id NVARCHAR(50) NOT NULL,
        username NVARCHAR(50) NOT NULL,
        hashPassword NVARCHAR(255) NOT NULL,
        role NVARCHAR(30) NOT NULL,
        email NVARCHAR(120) NULL,
        avatarUrl NVARCHAR(500) NULL,
        createdAt DATETIME2 NOT NULL CONSTRAINT df_users_createdAt DEFAULT SYSUTCDATETIME(),
        updatedAt DATETIME2 NOT NULL CONSTRAINT df_users_updatedAt DEFAULT SYSUTCDATETIME(),

        CONSTRAINT pk_users PRIMARY KEY (id),
        CONSTRAINT uq_users_username UNIQUE (username),
        CONSTRAINT uq_users_email UNIQUE (email)
    );
    PRINT N'Đã tạo bảng users.';
END
GO


IF OBJECT_ID(N'dbo.customer', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.customer (
        id NVARCHAR(50) NOT NULL,
        userId NVARCHAR(50) NOT NULL,
        name NVARCHAR(120) NOT NULL,
        dateOfBirth DATE NULL,
        gender BIT NOT NULL CONSTRAINT df_customer_gender DEFAULT 1, 
        address NVARCHAR(500) NULL,
        phone NVARCHAR(20) NULL,

        CONSTRAINT pk_customer PRIMARY KEY (id),
        CONSTRAINT uq_customer_userId UNIQUE (userId),
        CONSTRAINT fk_customer_users FOREIGN KEY (userId) REFERENCES dbo.users(id) ON DELETE CASCADE
    );
    PRINT N'Đã tạo bảng customer.';
END
GO

IF OBJECT_ID(N'dbo.product', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.product (
        id NVARCHAR(50) NOT NULL,
        name NVARCHAR(150) NOT NULL,
        price BIGINT NOT NULL,
        stockQuantity BIGINT NOT NULL,
        description NVARCHAR(1000) NULL,
        imageUrl NVARCHAR(500) NULL,
        status BIT NOT NULL CONSTRAINT df_product_status DEFAULT 1, 

        CONSTRAINT pk_product PRIMARY KEY (id),
        CONSTRAINT ck_product_price CHECK (price >= 0),
        CONSTRAINT ck_product_stockQuantity CHECK (stockQuantity >= 0)
    );
    PRINT N'Đã tạo bảng product.';
END
GO

IF OBJECT_ID(N'dbo.package', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.package (
        id NVARCHAR(50) NOT NULL,
        name NVARCHAR(150) NOT NULL,
        description NVARCHAR(1000) NULL,
        durationInDays BIGINT NOT NULL,
        price BIGINT NOT NULL,
        status BIT NOT NULL CONSTRAINT df_package_status DEFAULT 1, 

        CONSTRAINT pk_package PRIMARY KEY (id),
        CONSTRAINT ck_package_durationInDays CHECK (durationInDays > 0),
        CONSTRAINT ck_package_price CHECK (price >= 0)
    );
    PRINT N'Đã tạo bảng package.';
END
GO

IF OBJECT_ID(N'dbo.orders', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.orders (
        id NVARCHAR(50) NOT NULL,
        customerId NVARCHAR(50) NOT NULL,
        totalAmount BIGINT NOT NULL,
        status NVARCHAR(30) NOT NULL CONSTRAINT df_orders_status DEFAULT 'PENDING',
        createdAt DATETIME2 NOT NULL CONSTRAINT df_orders_createdAt DEFAULT SYSUTCDATETIME(),

        CONSTRAINT pk_orders PRIMARY KEY (id),
        CONSTRAINT fk_orders_customer FOREIGN KEY (customerId) REFERENCES dbo.customer(id),
        CONSTRAINT ck_orders_totalAmount CHECK (totalAmount >= 0)
    );
    PRINT N'Đã tạo bảng orders.';
END
GO

IF OBJECT_ID(N'dbo.order_items', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.order_items (
        id NVARCHAR(50) NOT NULL,
        orderId NVARCHAR(50) NOT NULL,
        packageId NVARCHAR(50) NULL,
        productId NVARCHAR(50) NULL,
        quantity BIGINT NOT NULL,
        price BIGINT NOT NULL,

        CONSTRAINT pk_order_items PRIMARY KEY (id),
        CONSTRAINT fk_order_items_orders FOREIGN KEY (orderId) REFERENCES dbo.orders(id) ON DELETE CASCADE,
        CONSTRAINT fk_order_items_package FOREIGN KEY (packageId) REFERENCES dbo.package(id),
        CONSTRAINT fk_order_items_product FOREIGN KEY (productId) REFERENCES dbo.product(id),
        CONSTRAINT ck_order_items_quantity CHECK (quantity > 0),
        CONSTRAINT ck_order_items_price CHECK (price >= 0),
        CONSTRAINT ck_order_items_reference CHECK (
            (packageId IS NOT NULL AND productId IS NULL)
            OR (packageId IS NULL AND productId IS NOT NULL)
        ),
        CONSTRAINT ck_order_items_package_quantity CHECK (
            packageId IS NULL OR quantity = 1
        )
    );
    PRINT N'Đã tạo bảng order_items.';
END
GO

IF OBJECT_ID(N'dbo.payment', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.payment (
        id NVARCHAR(50) NOT NULL,
        orderId NVARCHAR(50) NOT NULL,
        totalAmount BIGINT NOT NULL,
        paymentMethod NVARCHAR(30) NOT NULL,   
        paymentStatus NVARCHAR(30) NOT NULL CONSTRAINT df_payment_status DEFAULT 'PENDING', -- PENDING, SUCCESS, FAILED, CANCELLED
        paymentDate DATETIME2 NULL,

        CONSTRAINT pk_payment PRIMARY KEY (id),
        CONSTRAINT fk_payment_orders FOREIGN KEY (orderId) REFERENCES dbo.orders(id),
        CONSTRAINT ck_payment_totalAmount CHECK (totalAmount >= 0)
    );
    PRINT N'Đã tạo bảng payment.';
END
GO

IF OBJECT_ID(N'dbo.subscription', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.subscription (
        id NVARCHAR(50) NOT NULL,
        customerId NVARCHAR(50) NOT NULL,
        packageId NVARCHAR(50) NOT NULL,
        startDate DATETIME2 NOT NULL,
        endDate DATETIME2 NOT NULL,
        status NVARCHAR(30) NOT NULL CONSTRAINT df_subscription_status DEFAULT 'ACTIVE', -- ACTIVE, QUEUED, EXPIRED, CANCELLED

        CONSTRAINT pk_subscription PRIMARY KEY (id),
        CONSTRAINT fk_subscription_customer FOREIGN KEY (customerId) REFERENCES dbo.customer(id),
        CONSTRAINT fk_subscription_package FOREIGN KEY (packageId) REFERENCES dbo.package(id),
        CONSTRAINT ck_subscription_dates CHECK (endDate >= startDate)
    );
    PRINT N'Đã tạo bảng subscription.';
END
GO


IF OBJECT_ID(N'dbo.invoices', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.invoices (
        id NVARCHAR(50) NOT NULL,
        invoiceNumber NVARCHAR(50) NOT NULL,
        orderId NVARCHAR(50) NOT NULL,
        totalPaid BIGINT NOT NULL,
        issuedDate DATETIME2 NOT NULL CONSTRAINT df_invoices_issuedDate DEFAULT SYSUTCDATETIME(),

        CONSTRAINT pk_invoices PRIMARY KEY (id),
        CONSTRAINT uq_invoices_invoiceNumber UNIQUE (invoiceNumber),
        CONSTRAINT uq_invoices_orderId UNIQUE (orderId),
        CONSTRAINT fk_invoices_orders FOREIGN KEY (orderId) REFERENCES dbo.orders(id),
        CONSTRAINT ck_invoices_totalPaid CHECK (totalPaid >= 0)
    );
    PRINT N'Đã tạo bảng invoices.';
END
GO

IF OBJECT_ID(N'dbo.cart', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.cart (
        id NVARCHAR(50) NOT NULL,
        customerId NVARCHAR(50) NOT NULL,
        createdAt DATETIME2 NOT NULL CONSTRAINT df_cart_createdAt DEFAULT SYSUTCDATETIME(),
        updatedAt DATETIME2 NOT NULL CONSTRAINT df_cart_updatedAt DEFAULT SYSUTCDATETIME(),

        CONSTRAINT pk_cart PRIMARY KEY (id),
        CONSTRAINT uq_cart_customerId UNIQUE (customerId),
        CONSTRAINT fk_cart_customer FOREIGN KEY (customerId) REFERENCES dbo.customer(id) ON DELETE CASCADE
    );
END
GO

IF OBJECT_ID(N'dbo.cart_items', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.cart_items (
        id NVARCHAR(50) NOT NULL,
        cartId NVARCHAR(50) NOT NULL,
        packageId NVARCHAR(50) NULL,
        productId NVARCHAR(50) NULL,
        quantity BIGINT NOT NULL CONSTRAINT df_cart_items_quantity DEFAULT 1,

        CONSTRAINT pk_cart_items PRIMARY KEY (id),
        CONSTRAINT fk_cart_items_cart FOREIGN KEY (cartId) REFERENCES dbo.cart(id) ON DELETE CASCADE,
        CONSTRAINT fk_cart_items_package FOREIGN KEY (packageId) REFERENCES dbo.package(id),
        CONSTRAINT fk_cart_items_product FOREIGN KEY (productId) REFERENCES dbo.product(id),
        CONSTRAINT ck_cart_items_quantity CHECK (quantity > 0),
        CONSTRAINT ck_cart_items_reference CHECK (
            (packageId IS NOT NULL AND productId IS NULL)
            OR (packageId IS NULL AND productId IS NOT NULL)
        ),
        CONSTRAINT ck_cart_items_package_quantity CHECK (
            packageId IS NULL OR quantity = 1
        )
    );
END
GO



IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_orders_customerId_createdAt' AND object_id = OBJECT_ID(N'dbo.orders'))
    CREATE INDEX ix_orders_customerId_createdAt ON dbo.orders(customerId, createdAt DESC);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_order_items_orderId' AND object_id = OBJECT_ID(N'dbo.order_items'))
    CREATE INDEX ix_order_items_orderId ON dbo.order_items(orderId);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_payment_orderId_paymentStatus' AND object_id = OBJECT_ID(N'dbo.payment'))
    CREATE INDEX ix_payment_orderId_paymentStatus ON dbo.payment(orderId, paymentStatus);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_subscription_customerId_status_endDate' AND object_id = OBJECT_ID(N'dbo.subscription'))
    CREATE INDEX ix_subscription_customerId_status_endDate ON dbo.subscription(customerId, status, endDate);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_subscription_startDate' AND object_id = OBJECT_ID(N'dbo.subscription'))
    CREATE INDEX ix_subscription_startDate ON dbo.subscription(startDate);

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_invoices_orderId' AND object_id = OBJECT_ID(N'dbo.invoices'))
    CREATE INDEX ix_invoices_orderId ON dbo.invoices(orderId);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'ix_cart_items_cartId' AND object_id = OBJECT_ID(N'dbo.cart_items'))
    CREATE INDEX ix_cart_items_cartId ON dbo.cart_items(cartId);
GO

-- Mật khẩu mặc định của tài khoản mẫu là: password
-- BCrypt Hash: $2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd0P1R2sOz32P9fy



IF NOT EXISTS (SELECT 1 FROM dbo.users WHERE id = 'US_ADMIN')
BEGIN
    INSERT INTO dbo.users (id, username, hashPassword, role, email, avatarUrl, createdAt, updatedAt)
    VALUES 
    ('US_ADMIN', 'admin', '$2a$10$NcNwn0OxN2fqLyFXAIQpr.bGM6qussJvsuuAW0bFe1qOtQumFfbbG', 'ROLE_ADMIN', 'admin@doan.vn', 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150', SYSUTCDATETIME(), SYSUTCDATETIME()),
    ('US_USER01', 'nguyenvana', '$2a$10$NcNwn0OxN2fqLyFXAIQpr.bGM6qussJvsuuAW0bFe1qOtQumFfbbG', 'ROLE_USER', 'vana@gmail.com', 'https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=150', SYSUTCDATETIME(), SYSUTCDATETIME()),
    ('US_USER02', 'tranthib', '$2a$10$NcNwn0OxN2fqLyFXAIQpr.bGM6qussJvsuuAW0bFe1qOtQumFfbbG', 'ROLE_USER', 'thib@gmail.com', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150', SYSUTCDATETIME(), SYSUTCDATETIME());
    PRINT N'Đã thêm dữ liệu mẫu bảng users.';
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.customer WHERE id = 'CUS_001')
BEGIN
    INSERT INTO dbo.customer (id, userId, name, dateOfBirth, gender, address, phone)
    VALUES 
    ('CUS_ADMIN', 'US_ADMIN', N'Quản Trị Viên Hệ Thống', '1990-01-01', 1, N'Trụ sở WebGym, Q.1, TP.HCM', '0909999999'),
    ('CUS_001', 'US_USER01', N'Nguyễn Văn A', '1995-05-15', 1, N'123 Đường Lê Lợi, Phường Bến Nghé, Quận 1, TP.HCM', '0901234567'),
    ('CUS_002', 'US_USER02', N'Trần Thị B', '1998-10-20', 0, N'456 Đường Nguyễn Huệ, Quận 1, TP.HCM', '0987654321');
    PRINT N'Đã thêm dữ liệu mẫu bảng customer.';
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.product WHERE id = 'PROD_001')
BEGIN
    INSERT INTO dbo.product (id, name, price, stockQuantity, description, imageUrl, status)
    VALUES 
    ('PROD_001', N'Whey Protein Isolate 5lbs (Vị Chocolate)', 1650000, 50, N'Dòng whey tinh khiết bổ sung đạm phục hồi cơ bắp cực nhanh sau buổi tập.', '/images/product-whey.jpg', 1),
    ('PROD_002', N'Bình Lắc Tập Gym Shaker 700ml', 120000, 100, N'Bình lắc cao cấp không chứa BPA, có kèm banh lắc lò xo tiện dụng.', '/images/product-shaker.jpg', 1),
    ('PROD_003', N'Găng Tay Tập Gym Có Đệm Lưng', 180000, 80, N'Găng tay bảo vệ lòng bàn tay, hỗ trợ cổ tay khi đẩy tạ nặng.', '/images/product-gloves.jpg', 1),
    ('PROD_004', N'Dây Kháng Lực Band Tập Mông Đùi', 150000, 60, N'Dây tập đàn hồi cao cấp, đa dạng mức độ co giãn cho bài tập đa dạng.', '/images/product-band.jpg', 1);
    PRINT N'Đã thêm dữ liệu mẫu bảng product.';
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.package WHERE id = 'PKG_001')
BEGIN
    INSERT INTO dbo.package (id, name, description, durationInDays, price, status)
    VALUES 
    ('PKG_001', N'Gói Tập 1 Tháng (Basic)', N'Tập luyện không giới hạn khung giờ, sử dụng đầy đủ máy móc và tiện ích phòng tắm, tủ đồ.', 30, 450000, 1),
    ('PKG_002', N'Gói Tập 3 Tháng (Standard)', N'Tặng thêm 1 buổi hướng dẫn với Huấn luyện viên cá nhân (PT) và đo InBody miễn phí.', 90, 1200000, 1),
    ('PKG_003', N'Gói Tập 6 Tháng (VIP)', N'Đầy đủ quyền lợi, phòng xông hơi Sauna thảo dược và tặng bình nước cao cấp.', 180, 2200000, 1),
    ('PKG_004', N'Gói Tập 12 Tháng (Diamond)', N'Gói tập ưu đãi đặc quyền cả năm, tặng 5 buổi PT riêng, vé mời bạn bè 1 lần/tháng.', 365, 3800000, 1);
    PRINT N'Đã thêm dữ liệu mẫu bảng package.';
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.subscription WHERE id = 'SUB_001')
BEGIN
    INSERT INTO dbo.subscription (id, customerId, packageId, startDate, endDate, status)
    VALUES 
    ('SUB_001', 'CUS_001', 'PKG_001', SYSUTCDATETIME(), DATEADD(day, 30, SYSUTCDATETIME()), 'ACTIVE'),
    ('SUB_002', 'CUS_002', 'PKG_002', SYSUTCDATETIME(), DATEADD(day, 90, SYSUTCDATETIME()), 'ACTIVE');
    PRINT N'Đã thêm dữ liệu mẫu bảng subscription.';
END
GO

IF NOT EXISTS (SELECT 1 FROM dbo.orders WHERE id = 'ORD_001')
BEGIN
    INSERT INTO dbo.orders (id, customerId, totalAmount, status, createdAt)
    VALUES ('ORD_001', 'CUS_001', 570000, 'COMPLETED', SYSUTCDATETIME());

    INSERT INTO dbo.order_items (id, orderId, packageId, productId, quantity, price)
    VALUES 
    ('ITEM_001', 'ORD_001', 'PKG_001', NULL, 1, 450000),
    ('ITEM_002', 'ORD_001', NULL, 'PROD_002', 1, 120000);

    INSERT INTO dbo.payment (id, orderId, totalAmount, paymentMethod, paymentStatus, paymentDate)
    VALUES ('PAY_001', 'ORD_001', 570000, 'BANK_TRANSFER', 'SUCCESS', SYSUTCDATETIME());

    INSERT INTO dbo.invoices (id, invoiceNumber, orderId, totalPaid, issuedDate)
    VALUES ('INV_001', 'HD20261017001', 'ORD_001', 570000, SYSUTCDATETIME());

    PRINT N'Đã thêm dữ liệu mẫu đơn hàng, chi tiết đơn, thanh toán và hóa đơn.';
END
GO


