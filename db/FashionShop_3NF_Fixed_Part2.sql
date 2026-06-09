/*
================================================================================
FASHIONSHOP DATABASE - PART 2: Remaining Tables + Sample Data
================================================================================
*/

USE FashionShopDB1;
GO

-- ============================================================================
-- MODULE 5: PAYMENT
-- ============================================================================

CREATE TABLE payment_methods (
    payment_method_id INT IDENTITY(1,1) NOT NULL,
    method_code VARCHAR(50) NOT NULL,
    method_name NVARCHAR(100) NOT NULL,
    description NVARCHAR(500) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_PaymentMethods PRIMARY KEY CLUSTERED (payment_method_id),
    CONSTRAINT UQ_PaymentMethods_Code UNIQUE (method_code)
);
GO

PRINT 'Created: payment_methods';
GO

CREATE TABLE payment_transactions (
    transaction_id BIGINT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    transaction_number VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    gateway_transaction_id VARCHAR(255) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_PaymentTransactions PRIMARY KEY CLUSTERED (transaction_id),
    CONSTRAINT FK_PaymentTransactions_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT UQ_PaymentTransactions_Number UNIQUE (transaction_number),
    CONSTRAINT CK_PaymentTransactions_Status CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED'))
);
GO

PRINT 'Created: payment_transactions';
GO

-- ============================================================================
-- MODULE 6: SHIPPING
-- ============================================================================

CREATE TABLE shipping_methods (
    shipping_method_id INT IDENTITY(1,1) NOT NULL,
    method_name NVARCHAR(100) NOT NULL,
    base_fee DECIMAL(18,2) NOT NULL DEFAULT 0,
    estimated_days INT NOT NULL DEFAULT 3,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ShippingMethods PRIMARY KEY CLUSTERED (shipping_method_id),
    CONSTRAINT UQ_ShippingMethods_Name UNIQUE (method_name)
);
GO

PRINT 'Created: shipping_methods';
GO

CREATE TABLE shipping_tracking (
    tracking_id INT IDENTITY(1,1) NOT NULL,
    order_id INT NOT NULL,
    shipping_method_id INT NOT NULL,
    tracking_number VARCHAR(100) NULL,
    current_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ShippingTracking PRIMARY KEY CLUSTERED (tracking_id),
    CONSTRAINT FK_ShippingTracking_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT FK_ShippingTracking_ShippingMethods FOREIGN KEY (shipping_method_id) REFERENCES shipping_methods(shipping_method_id),
    CONSTRAINT UQ_ShippingTracking_Order UNIQUE (order_id)
);
GO

PRINT 'Created: shipping_tracking';
GO

-- ============================================================================
-- MODULE 7: PROMOTIONS
-- ============================================================================

CREATE TABLE coupons (
    coupon_id INT IDENTITY(1,1) NOT NULL,
    coupon_code VARCHAR(50) NOT NULL,
    coupon_type VARCHAR(20) NOT NULL,
    discount_value DECIMAL(18,2) NOT NULL,
    min_order_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    usage_limit INT NULL,
    used_count INT NOT NULL DEFAULT 0,
    start_date DATETIME2(7) NOT NULL,
    end_date DATETIME2(7) NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Coupons PRIMARY KEY CLUSTERED (coupon_id),
    CONSTRAINT UQ_Coupons_Code UNIQUE (coupon_code),
    CONSTRAINT CK_Coupons_Type CHECK (coupon_type IN ('PERCENTAGE', 'FIXED_AMOUNT', 'FREE_SHIPPING'))
);
GO

PRINT 'Created: coupons';
GO

CREATE TABLE coupon_usage (
    usage_id INT IDENTITY(1,1) NOT NULL,
    coupon_id INT NOT NULL,
    user_id INT NOT NULL,
    order_id INT NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL,
    used_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_CouponUsage PRIMARY KEY CLUSTERED (usage_id),
    CONSTRAINT FK_CouponUsage_Coupons FOREIGN KEY (coupon_id) REFERENCES coupons(coupon_id),
    CONSTRAINT FK_CouponUsage_Users FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT FK_CouponUsage_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT UQ_CouponUsage_Order UNIQUE (order_id)
);
GO

PRINT 'Created: coupon_usage';
GO

CREATE TABLE promotions (
    promotion_id INT IDENTITY(1,1) NOT NULL,
    promotion_code VARCHAR(50) NOT NULL,
    promotion_name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    start_date DATETIME2(7) NOT NULL,
    end_date DATETIME2(7) NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Promotions PRIMARY KEY CLUSTERED (promotion_id),
    CONSTRAINT UQ_Promotions_Code UNIQUE (promotion_code)
);
GO

PRINT 'Created: promotions';
GO

CREATE TABLE promotion_products (
    promotion_product_id INT IDENTITY(1,1) NOT NULL,
    promotion_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_PromotionProducts PRIMARY KEY CLUSTERED (promotion_product_id),
    CONSTRAINT FK_PromotionProducts_Promotions FOREIGN KEY (promotion_id) REFERENCES promotions(promotion_id) ON DELETE CASCADE,
    CONSTRAINT FK_PromotionProducts_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id) ON DELETE CASCADE
);
GO

PRINT 'Created: promotion_products';
GO

-- ============================================================================
-- MODULE 8: FLASH SALE
-- ============================================================================

CREATE TABLE flash_sales (
    flash_sale_id INT IDENTITY(1,1) NOT NULL,
    flash_sale_name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX) NULL,
    start_time DATETIME2(7) NOT NULL,
    end_time DATETIME2(7) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    is_enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_FlashSales PRIMARY KEY CLUSTERED (flash_sale_id),
    CONSTRAINT CK_FlashSales_Status CHECK (status IN ('UPCOMING', 'ACTIVE', 'ENDED', 'CANCELLED'))
);
GO

PRINT 'Created: flash_sales';
GO

CREATE TABLE flash_sale_products (
    flash_sale_product_id INT IDENTITY(1,1) NOT NULL,
    flash_sale_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    original_price DECIMAL(18,2) NOT NULL,
    flash_sale_price DECIMAL(18,2) NOT NULL,
    discount_percent DECIMAL(5,2) NOT NULL,
    total_quantity INT NOT NULL,
    remaining_quantity INT NOT NULL,
    sold_quantity INT NOT NULL DEFAULT 0,
    max_quantity_per_user INT NOT NULL DEFAULT 5,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_FlashSaleProducts PRIMARY KEY CLUSTERED (flash_sale_product_id),
    CONSTRAINT FK_FlashSaleProducts_FlashSales FOREIGN KEY (flash_sale_id) REFERENCES flash_sales(flash_sale_id) ON DELETE CASCADE,
    CONSTRAINT FK_FlashSaleProducts_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id),
    CONSTRAINT CK_FlashSaleProducts_Price CHECK (flash_sale_price < original_price),
    CONSTRAINT CK_FlashSaleProducts_Remaining CHECK (remaining_quantity >= 0)
);
GO

PRINT 'Created: flash_sale_products';
GO

CREATE TABLE flash_sale_orders (
    flash_sale_order_id INT IDENTITY(1,1) NOT NULL,
    flash_sale_id INT NOT NULL,
    flash_sale_product_id INT NOT NULL,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(18,2) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_FlashSaleOrders PRIMARY KEY CLUSTERED (flash_sale_order_id),
    CONSTRAINT FK_FlashSaleOrders_FlashSales FOREIGN KEY (flash_sale_id) REFERENCES flash_sales(flash_sale_id),
    CONSTRAINT FK_FlashSaleOrders_FlashSaleProducts FOREIGN KEY (flash_sale_product_id) REFERENCES flash_sale_products(flash_sale_product_id),
    CONSTRAINT FK_FlashSaleOrders_Orders FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT FK_FlashSaleOrders_Users FOREIGN KEY (user_id) REFERENCES users(user_id)
);
GO

PRINT 'Created: flash_sale_orders';
GO

CREATE TABLE flash_sale_user_limits (
    limit_id INT IDENTITY(1,1) NOT NULL,
    flash_sale_id INT NOT NULL,
    flash_sale_product_id INT NOT NULL,
    user_id INT NOT NULL,
    purchased_quantity INT NOT NULL DEFAULT 0,
    last_purchase_at DATETIME2(7) NULL,
    
    CONSTRAINT PK_FlashSaleUserLimits PRIMARY KEY CLUSTERED (limit_id),
    CONSTRAINT FK_FlashSaleUserLimits_FlashSales FOREIGN KEY (flash_sale_id) REFERENCES flash_sales(flash_sale_id) ON DELETE CASCADE,
    CONSTRAINT FK_FlashSaleUserLimits_FlashSaleProducts FOREIGN KEY (flash_sale_product_id) REFERENCES flash_sale_products(flash_sale_product_id),
    CONSTRAINT FK_FlashSaleUserLimits_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
GO

PRINT 'Created: flash_sale_user_limits';
GO

-- ============================================================================
-- MODULE 9: REVIEWS
-- ============================================================================

CREATE TABLE reviews (
    review_id INT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    order_item_id INT NOT NULL,
    product_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    rating INT NOT NULL,
    comment NVARCHAR(MAX) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Reviews PRIMARY KEY CLUSTERED (review_id),
    CONSTRAINT FK_Reviews_Users FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT FK_Reviews_OrderItems FOREIGN KEY (order_item_id) REFERENCES order_items(order_item_id),
    CONSTRAINT FK_Reviews_Products FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT FK_Reviews_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id),
    CONSTRAINT UQ_Reviews_OrderItem UNIQUE (order_item_id),
    CONSTRAINT CK_Reviews_Rating CHECK (rating >= 1 AND rating <= 5),
    CONSTRAINT CK_Reviews_Status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);
GO

PRINT 'Created: reviews';
GO

CREATE TABLE review_media (
    media_id INT IDENTITY(1,1) NOT NULL,
    review_id INT NOT NULL,
    media_type VARCHAR(20) NOT NULL,
    media_url VARCHAR(500) NOT NULL,
    uploaded_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_ReviewMedia PRIMARY KEY CLUSTERED (media_id),
    CONSTRAINT FK_ReviewMedia_Reviews FOREIGN KEY (review_id) REFERENCES reviews(review_id) ON DELETE CASCADE,
    CONSTRAINT CK_ReviewMedia_Type CHECK (media_type IN ('IMAGE', 'VIDEO'))
);
GO

PRINT 'Created: review_media';
GO

-- ============================================================================
-- MODULE 10: SYSTEM
-- ============================================================================

CREATE TABLE inventory_logs (
    log_id BIGINT IDENTITY(1,1) NOT NULL,
    product_variant_id INT NOT NULL,
    stock_before INT NOT NULL,
    stock_change INT NOT NULL,
    stock_after INT NOT NULL,
    reason VARCHAR(100) NOT NULL,
    reference_type VARCHAR(50) NULL,
    reference_id INT NULL,
    note NVARCHAR(500) NULL,
    created_by INT NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_InventoryLogs PRIMARY KEY CLUSTERED (log_id),
    CONSTRAINT FK_InventoryLogs_ProductVariants FOREIGN KEY (product_variant_id) REFERENCES product_variants(product_variant_id),
    CONSTRAINT FK_InventoryLogs_CreatedBy FOREIGN KEY (created_by) REFERENCES users(user_id)
);
GO

PRINT 'Created: inventory_logs';
GO

CREATE TABLE notifications (
    notification_id BIGINT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    title NVARCHAR(255) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    is_read BIT NOT NULL DEFAULT 0,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Notifications PRIMARY KEY CLUSTERED (notification_id),
    CONSTRAINT FK_Notifications_Users FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
GO

CREATE NONCLUSTERED INDEX IX_Notifications_User ON notifications(user_id, is_read);
GO

PRINT 'Created: notifications';
GO

CREATE TABLE audit_logs (
    audit_id BIGINT IDENTITY(1,1) NOT NULL,
    user_id INT NOT NULL,
    action VARCHAR(100) NOT NULL,
    table_name VARCHAR(100) NOT NULL,
    record_id INT NOT NULL,
    old_data NVARCHAR(MAX) NULL,
    new_data NVARCHAR(MAX) NULL,
    ip_address VARCHAR(50) NULL,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_AuditLogs PRIMARY KEY CLUSTERED (audit_id),
    CONSTRAINT FK_AuditLogs_Users FOREIGN KEY (user_id) REFERENCES users(user_id)
);
GO

CREATE NONCLUSTERED INDEX IX_AuditLogs_User ON audit_logs(user_id, created_at DESC);
GO

PRINT 'Created: audit_logs';
GO

CREATE TABLE banners (
    banner_id INT IDENTITY(1,1) NOT NULL,
    banner_name NVARCHAR(255) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    link_url VARCHAR(500) NULL,
    banner_type VARCHAR(20) NOT NULL DEFAULT 'MAIN',
    start_date DATETIME2(7) NOT NULL,
    end_date DATETIME2(7) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_Banners PRIMARY KEY CLUSTERED (banner_id),
    CONSTRAINT CK_Banners_Type CHECK (banner_type IN ('MAIN', 'SECONDARY', 'POPUP'))
);
GO

PRINT 'Created: banners';
GO

CREATE TABLE system_settings (
    setting_id INT IDENTITY(1,1) NOT NULL,
    setting_key VARCHAR(100) NOT NULL,
    setting_value NVARCHAR(MAX) NOT NULL,
    setting_type VARCHAR(20) NOT NULL DEFAULT 'STRING',
    is_public BIT NOT NULL DEFAULT 0,
    updated_at DATETIME2(7) NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT PK_SystemSettings PRIMARY KEY CLUSTERED (setting_id),
    CONSTRAINT UQ_SystemSettings_Key UNIQUE (setting_key),
    CONSTRAINT CK_SystemSettings_Type CHECK (setting_type IN ('STRING', 'NUMBER', 'BOOLEAN', 'JSON'))
);
GO

PRINT 'Created: system_settings';
GO

PRINT '=== All 38 tables created successfully ===';
GO

-- ============================================================================
-- SAMPLE DATA
-- ============================================================================

PRINT '=== Inserting Sample Data ===';
GO

-- Users
INSERT INTO users (full_name, email, password_hash, phone_number, role, status, email_verified)
VALUES
(N'Super Admin', 'superadmin@fashionshop.com', '$2a$10$hashedpassword', '0901234567', 'SUPER_ADMIN', 1, 1),
(N'Admin User', 'admin@fashionshop.com', '$2a$10$hashedpassword', '0901234568', 'ADMIN', 1, 1),
(N'Nguyễn Văn An', 'user1@example.com', '$2a$10$hashedpassword', '0912345001', 'USER', 1, 1),
(N'Trần Thị Bình', 'user2@example.com', '$2a$10$hashedpassword', '0912345002', 'USER', 1, 1),
(N'Lê Văn Cường', 'user3@example.com', '$2a$10$hashedpassword', '0912345003', 'USER', 1, 1);
GO

PRINT 'Inserted 5 users';
GO

-- Brands
INSERT INTO brands (brand_name, description, status)
VALUES
(N'Nike', N'Thương hiệu thể thao toàn cầu', 1),
(N'Adidas', N'Thương hiệu thể thao nổi tiếng', 1),
(N'Zara', N'Thương hiệu thời trang Tây Ban Nha', 1),
(N'H&M', N'Thời trang nhanh từ Thụy Điển', 1),
(N'Uniqlo', N'Thương hiệu Nhật Bản', 1);
GO

PRINT 'Inserted 5 brands';
GO

-- Colors
INSERT INTO colors (color_name, color_code)
VALUES
(N'Đen', '#000000'),
(N'Trắng', '#FFFFFF'),
(N'Xám', '#808080'),
(N'Đỏ', '#FF0000'),
(N'Xanh Dương', '#0000FF');
GO

PRINT 'Inserted 5 colors';
GO

-- Sizes
INSERT INTO sizes (size_name, size_order)
VALUES
('S', 2),
('M', 3),
('L', 4),
('XL', 5);
GO

PRINT 'Inserted 4 sizes';
GO

-- Categories
INSERT INTO categories (category_name, parent_id, description, display_order, status)
VALUES
(N'Áo Nam', NULL, N'Các loại áo dành cho nam', 1, 1),
(N'Áo Nữ', NULL, N'Các loại áo dành cho nữ', 2, 1),
(N'Quần Nam', NULL, N'Các loại quần dành cho nam', 3, 1);
GO

PRINT 'Inserted 3 categories';
GO

-- Products
DECLARE @CategoryAoNam INT = (SELECT category_id FROM categories WHERE category_name = N'Áo Nam');
DECLARE @BrandNike INT = (SELECT brand_id FROM brands WHERE brand_name = 'Nike');

INSERT INTO products (product_name, description, category_id, brand_id, view_count, status)
VALUES
(N'Áo Thun Nam Basic', N'Áo thun nam form rộng, chất liệu cotton 100%', @CategoryAoNam, @BrandNike, 150, 1),
(N'Áo Thun Nam Polo', N'Áo polo nam cổ bẻ, lịch sự', @CategoryAoNam, @BrandNike, 200, 1);
GO

PRINT 'Inserted 2 products';
GO

-- Product Variants
DECLARE @Product1 INT = (SELECT TOP 1 product_id FROM products WHERE product_name = N'Áo Thun Nam Basic');
DECLARE @ColorDen INT = (SELECT color_id FROM colors WHERE color_name = N'Đen');
DECLARE @ColorTrang INT = (SELECT color_id FROM colors WHERE color_name = N'Trắng');
DECLARE @SizeM INT = (SELECT size_id FROM sizes WHERE size_name = 'M');
DECLARE @SizeL INT = (SELECT size_id FROM sizes WHERE size_name = 'L');

INSERT INTO product_variants (product_id, color_id, size_id, sku, price, stock, status)
VALUES
(@Product1, @ColorDen, @SizeM, 'ATHN-BLK-M', 199000, 100, 1),
(@Product1, @ColorDen, @SizeL, 'ATHN-BLK-L', 199000, 80, 1),
(@Product1, @ColorTrang, @SizeM, 'ATHN-WHT-M', 199000, 120, 1);
GO

PRINT 'Inserted 3 product variants';
GO

-- Payment Methods
INSERT INTO payment_methods (method_code, method_name, is_active, display_order)
VALUES
('COD', N'Thanh toán khi nhận hàng', 1, 1),
('VNPAY', N'VNPay', 1, 2),
('MOMO', N'MoMo', 1, 3);
GO

PRINT 'Inserted 3 payment methods';
GO

-- Shipping Methods
INSERT INTO shipping_methods (method_name, base_fee, estimated_days, is_active)
VALUES
(N'Giao hàng tiêu chuẩn', 30000, 4, 1),
(N'Giao hàng nhanh', 50000, 2, 1);
GO

PRINT 'Inserted 2 shipping methods';
GO

PRINT '=== Sample Data Insertion Completed ===';
PRINT '=== Database FashionShopDB1 is ready to use ===';
GO
