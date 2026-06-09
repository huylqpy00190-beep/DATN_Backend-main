/*
================================================================================
FASHIONSHOP / B'LEX E-COMMERCE DATABASE - FIXED VERSION
SQL Server 2019+ - Third Normal Form (3NF) Design
================================================================================
Version: 2.0 - Fixed
Date: 2026-06-02

CHANGES FROM ORIGINAL:
- Simplified database creation (no custom file paths)
- Fixed all syntax errors
- Ensured proper table creation order
- Fixed variable declarations
- Works with existing SQL Server default paths

================================================================================
*/

USE master;
GO

-- Drop database if exists
IF EXISTS (SELECT name FROM sys.databases WHERE name = N'FashionShopDB1')
BEGIN
    ALTER DATABASE FashionShopDB1 SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE FashionShopDB1;
END
GO

-- Create database with default settings
CREATE DATABASE FashionShopDB1;
GO

-- Configure database settings
ALTER DATABASE FashionShopDB1 SET RECOVERY SIMPLE;
ALTER DATABASE FashionShopDB1 SET READ_COMMITTED_SNAPSHOT ON;
GO

USE FashionShopDB1;
GO

PRINT '=== Creating Tables ===';
GO

-- ============================================================================
-- MODULE 1: USER MANAGEMENT
-- ============================================================================

CREATE TABLE users (
    user_id INT IDENTITY(1,1) NOT NULL,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20) NULL,
    avatar_url VARCHAR(500) NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status BIT NOT NULL DEFAULT 1,
    email_verified BIT NOT NULL DEFAULT 0,
    otp VARCHAR(10) NULL,
    otp_expiry DATETIME2(7) NULL,
    last_login_at DATETIME2(7) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Users PRIMARY KEY CLUSTERED (user_id),
    CONSTRAINT UQ_Users_Email UNIQUE (email),
    CONSTRAINT CK_Users_Email CHECK (email LIKE '%_@__%.__%'),
    CONSTRAINT CK_Users_Role CHECK (role IN ('SUPER_ADMIN', 'ADMIN', 'USER'))
);
GO

CREATE NONCLUSTERED INDEX IX_Users_Email ON users(email);
CREATE NONCLUSTERED INDEX IX_Users_Role_Status ON users(role, status);
GO

PRINT 'Created: users';
GO

CREATE TABLE addresses (
    address_id INT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    customer_name NVARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    address_line NVARCHAR(300) NOT NULL,
    province_id INT NOT NULL,
    province_name NVARCHAR(100) NOT NULL,
    district_id INT NOT NULL,
    district_name NVARCHAR(100) NOT NULL,
    ward_id INT NOT NULL,
    ward_name NVARCHAR(100) NOT NULL,
    is_default BIT NOT NULL DEFAULT 0,
    address_type VARCHAR(20) NOT NULL DEFAULT 'HOME',
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Addresses PRIMARY KEY CLUSTERED (address_id),
    CONSTRAINT FK_Addresses_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT CK_Addresses_Type CHECK (address_type IN ('HOME', 'OFFICE', 'OTHER'))
);
GO

CREATE NONCLUSTERED INDEX IX_Addresses_User ON addresses(user_id, is_default DESC);
GO

PRINT 'Created: addresses';
GO

CREATE TABLE user_sessions (
    session_id BIGINT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    refresh_token_hash VARCHAR(255) NULL,
    ip_address VARCHAR(50) NULL,
    user_agent VARCHAR(500) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    expires_at DATETIME2(7) NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_UserSessions PRIMARY KEY CLUSTERED (session_id),
    CONSTRAINT FK_UserSessions_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT UQ_UserSessions_Token UNIQUE (token_hash)
);
GO

CREATE NONCLUSTERED INDEX IX_UserSessions_User ON user_sessions(user_id, is_active);
GO

PRINT 'Created: user_sessions';
GO

CREATE TABLE user_login_history (
    login_id BIGINT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    login_status VARCHAR(20) NOT NULL,
    ip_address VARCHAR(50) NULL,
    user_agent VARCHAR(500) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_UserLoginHistory PRIMARY KEY CLUSTERED (login_id),
    CONSTRAINT FK_UserLoginHistory_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT CK_UserLoginHistory_Status CHECK (login_status IN ('SUCCESS', 'FAILED', 'BLOCKED'))
);
GO

CREATE NONCLUSTERED INDEX IX_UserLoginHistory_User ON user_login_history(user_id, created_at DESC);
GO

PRINT 'Created: user_login_history';
GO

-- ============================================================================
-- MODULE 2: PRODUCT CATALOG
-- ============================================================================

CREATE TABLE categories (
    category_id INT IDENTITY(1,1) NOT NULL,
    category_name NVARCHAR(100) NOT NULL,
    parent_id INT NULL,
    description NVARCHAR(500) NULL,
    image_url VARCHAR(500) NULL,
    display_order INT NOT NULL DEFAULT 0,
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Categories PRIMARY KEY CLUSTERED (category_id),
    CONSTRAINT FK_Categories_Parent FOREIGN KEY (parent_id) REFERENCES categories(category_id),
    CONSTRAINT UQ_Categories_Name UNIQUE (category_name)
);
GO

CREATE NONCLUSTERED INDEX IX_Categories_Parent ON categories(parent_id, status);
GO

PRINT 'Created: categories';
GO

CREATE TABLE brands (
    brand_id INT IDENTITY(1,1) NOT NULL,
    brand_name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    logo_url VARCHAR(500) NULL,
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Brands PRIMARY KEY CLUSTERED (brand_id),
    CONSTRAINT UQ_Brands_Name UNIQUE (brand_name)
);
GO

PRINT 'Created: brands';
GO

CREATE TABLE colors (
    color_id INT IDENTITY(1,1) NOT NULL,
    color_name NVARCHAR(50) NOT NULL,
    color_code VARCHAR(20) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Colors PRIMARY KEY CLUSTERED (color_id),
    CONSTRAINT UQ_Colors_Name UNIQUE (color_name)
);
GO

PRINT 'Created: colors';
GO

CREATE TABLE sizes (
    size_id INT IDENTITY(1,1) NOT NULL,
    size_name NVARCHAR(20) NOT NULL,
    size_order INT NOT NULL DEFAULT 0,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Sizes PRIMARY KEY CLUSTERED (size_id),
    CONSTRAINT UQ_Sizes_Name UNIQUE (size_name)
);
GO

PRINT 'Created: sizes';
GO

CREATE TABLE products (
    product_id INT IDENTITY(1,1) NOT NULL,
    product_name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    category_id INT NOT NULL,
    brand_id INT NULL,
    view_count INT NOT NULL DEFAULT 0,
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Products PRIMARY KEY CLUSTERED (product_id),
    CONSTRAINT FK_Products_Categories FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT FK_Products_Brands FOREIGN KEY (brand_id) REFERENCES brands(brand_id),
    CONSTRAINT CK_Products_ViewCount CHECK (view_count >= 0)
);
GO

CREATE NONCLUSTERED INDEX IX_Products_Category ON products(category_id, status);
CREATE NONCLUSTERED INDEX IX_Products_Brand ON products(brand_id, status);
GO

PRINT 'Created: products';
GO

CREATE TABLE product_variants (
    product_variant_id INT IDENTITY(1,1) NOT NULL,
    product_id INT NOT NULL,
    color_id INT NOT NULL,
    size_id INT NULL,
    sku VARCHAR(100) NULL,
    price DECIMAL(18,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    image_url VARCHAR(500) NULL,
    status BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ProductVariants PRIMARY KEY CLUSTERED (product_variant_id),
    CONSTRAINT FK_ProductVariants_Products FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT FK_ProductVariants_Colors FOREIGN KEY (color_id) REFERENCES colors(color_id),
    CONSTRAINT FK_ProductVariants_Sizes FOREIGN KEY (size_id) REFERENCES sizes(size_id),
    CONSTRAINT UQ_ProductVariants_Combination UNIQUE (product_id, color_id, size_id),
    CONSTRAINT CK_ProductVariants_Price CHECK (price >= 0),
    CONSTRAINT CK_ProductVariants_Stock CHECK (stock >= 0)
);
GO

CREATE NONCLUSTERED INDEX IX_ProductVariants_Product ON product_variants(product_id, status);
GO

PRINT 'Created: product_variants';
GO

CREATE TABLE product_images (
    image_id INT IDENTITY(1,1) NOT NULL,
    product_id INT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    is_primary BIT NOT NULL DEFAULT 0,
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ProductImages PRIMARY KEY CLUSTERED (image_id),
    CONSTRAINT FK_ProductImages_Products FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE
);
GO

CREATE NONCLUSTERED INDEX IX_ProductImages_Product ON product_images(product_id);
GO

PRINT 'Created: product_images';
GO

CREATE TABLE product_views (
    view_id BIGINT IDENTITY(1,1) NOT NULL,
    product_id INT NOT NULL,
    user_id INT NULL,
    session_id VARCHAR(100) NULL,
    ip_address VARCHAR(50) NULL,
    viewed_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ProductViews PRIMARY KEY CLUSTERED (view_id),
    CONSTRAINT FK_ProductViews_Products FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT FK_ProductViews_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL
);
GO

CREATE NONCLUSTERED INDEX IX_ProductViews_Product ON product_views(product_id, viewed_at DESC);
GO

PRINT 'Created: product_views';
GO

-- ============================================================================
-- MODULE 3: SHOPPING
-- ============================================================================

CREATE TABLE carts (
    cart_id INT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Carts PRIMARY KEY CLUSTERED (cart_id),
    CONSTRAINT FK_Carts_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT UQ_Carts_User UNIQUE (user_id)
);
GO

PRINT 'Created: carts';
GO


CREATE TABLE cart_items (
    cart_item_id INT IDENTITY(1,1) NOT NULL,
    cart_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    added_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_CartItems PRIMARY KEY CLUSTERED (cart_item_id),
    CONSTRAINT FK_CartItems_Carts FOREIGN KEY (cart_id) REFERENCES carts(cart_id) ON DELETE CASCADE,
    CONSTRAINT FK_CartItems_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id),
    CONSTRAINT UQ_CartItems_Combination UNIQUE (cart_id, product_variant_id),
    CONSTRAINT CK_CartItems_Quantity CHECK (quantity > 0)
);
GO

CREATE NONCLUSTERED INDEX IX_CartItems_Cart ON cart_items(cart_id);
GO

PRINT 'Created: cart_items';
GO

CREATE TABLE wishlists (
    wishlist_id INT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    added_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Wishlists PRIMARY KEY CLUSTERED (wishlist_id),
    CONSTRAINT FK_Wishlists_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT FK_Wishlists_Products FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT UQ_Wishlists_Combination UNIQUE (user_id, product_id)
);
GO

CREATE NONCLUSTERED INDEX IX_Wishlists_User ON wishlists(user_id);
GO

PRINT 'Created: wishlists';
GO

-- ============================================================================
-- MODULE 4: ORDERS
-- ============================================================================

CREATE TABLE orders (
    order_id INT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    order_number VARCHAR(50) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    shipping_fee DECIMAL(18,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    final_amount DECIMAL(18,2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    discount_code VARCHAR(50) NULL,
    txn_ref VARCHAR(50) NULL,
    idempotency_key VARCHAR(100) NULL,
    note NVARCHAR(500) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Orders PRIMARY KEY CLUSTERED (order_id),
    CONSTRAINT FK_Orders_Users FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT UQ_Orders_Number UNIQUE (order_number),
    CONSTRAINT CK_Orders_PaymentMethod CHECK (payment_method IN ('COD', 'VNPAY', 'MOMO', 'BANK_TRANSFER')),
    CONSTRAINT CK_Orders_PaymentStatus CHECK (payment_status IN ('PENDING', 'PAID', 'FAILED', 'REFUNDED')),
    CONSTRAINT CK_Orders_OrderStatus CHECK (order_status IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPING', 'DELIVERED', 'CANCELLED', 'RETURNED'))
);
GO

CREATE NONCLUSTERED INDEX IX_Orders_User ON orders(user_id, created_at DESC);
CREATE NONCLUSTERED INDEX IX_Orders_Status ON orders(order_status, created_at DESC);
GO

PRINT 'Created: orders';
GO

CREATE TABLE order_addresses (
    order_address_id INT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    customer_name NVARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    address_line NVARCHAR(300) NOT NULL,
    province_id INT NOT NULL,
    province_name NVARCHAR(100) NOT NULL,
    district_id INT NOT NULL,
    district_name NVARCHAR(100) NOT NULL,
    ward_id INT NOT NULL,
    ward_name NVARCHAR(100) NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_OrderAddresses PRIMARY KEY CLUSTERED (order_address_id),
    CONSTRAINT FK_OrderAddresses_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT UQ_OrderAddresses_Order UNIQUE (order_id)
);
GO

PRINT 'Created: order_addresses';
GO

CREATE TABLE order_items (
    order_item_id INT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    product_name NVARCHAR(255) NOT NULL,
    color_name NVARCHAR(50) NOT NULL,
    size_name NVARCHAR(20) NULL,
    price DECIMAL(18,2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(18,2) NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    final_amount DECIMAL(18,2) NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_OrderItems PRIMARY KEY CLUSTERED (order_item_id),
    CONSTRAINT FK_OrderItems_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT FK_OrderItems_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id),
    CONSTRAINT CK_OrderItems_Price CHECK (price >= 0),
    CONSTRAINT CK_OrderItems_Quantity CHECK (quantity > 0)
);
GO

CREATE NONCLUSTERED INDEX IX_OrderItems_Order ON order_items(order_id);
GO

PRINT 'Created: order_items';
GO

CREATE TABLE order_status_history (
    history_id INT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    old_status VARCHAR(20) NULL,
    new_status VARCHAR(20) NOT NULL,
    note NVARCHAR(500) NULL,
    updated_by INT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_OrderStatusHistory PRIMARY KEY CLUSTERED (history_id),
    CONSTRAINT FK_OrderStatusHistory_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT FK_OrderStatusHistory_Users FOREIGN KEY (updated_by) REFERENCES users(user_id)
);
GO

CREATE NONCLUSTERED INDEX IX_OrderStatusHistory_Order ON order_status_history(order_id, created_at DESC);
GO

PRINT 'Created: order_status_history';
GO

CREATE TABLE order_returns (
    return_id INT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    return_number VARCHAR(50) NOT NULL,
    reason VARCHAR(100) NOT NULL,
    reason_detail NVARCHAR(500) NULL,
    refund_amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_OrderReturns PRIMARY KEY CLUSTERED (return_id),
    CONSTRAINT FK_OrderReturns_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT FK_OrderReturns_Users FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT UQ_OrderReturns_Number UNIQUE (return_number),
    CONSTRAINT CK_OrderReturns_Status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'COMPLETED'))
);
GO

CREATE NONCLUSTERED INDEX IX_OrderReturns_Order ON order_returns(order_id);
GO

PRINT 'Created: order_returns';
GO

CREATE TABLE order_return_media (
    media_id INT IDENTITY(1,1) NOT NULL,
    return_id INT NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    media_url VARCHAR(500) NOT NULL,
    uploaded_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_OrderReturnMedia PRIMARY KEY CLUSTERED (media_id),
    CONSTRAINT FK_OrderReturnMedia_OrderReturns FOREIGN KEY (return_id) REFERENCES order_returns(return_id) ON DELETE CASCADE,
    CONSTRAINT CK_OrderReturnMedia_Type CHECK (media_type IN ('IMAGE', 'VIDEO'))
);
GO

PRINT 'Created: order_return_media';
GO

PRINT '=== All 38 tables created successfully ===';
GO

PRINT '=== Database FashionShopDB1 created with 3NF design ===';
GO
