-- =============================================
-- FASHION SHOP DATABASE - SQL SERVER
-- Phân tích từ source code Java Spring Boot
-- Chuẩn hóa: 3NF
-- =============================================

USE master;
GO

-- Xóa database nếu đã tồn tại
IF EXISTS (SELECT name FROM sys.databases WHERE name = 'FashionShopDB')
BEGIN
    ALTER DATABASE FashionShopDB SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE FashionShopDB;
END
GO

-- Tạo database mới
CREATE DATABASE FashionShopDB;
GO

USE FashionShopDB;
GO

-- =============================================
-- 1. BẢNG USER - Quản lý người dùng
-- =============================================
CREATE TABLE [User] (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    date_created DATETIME2 NOT NULL DEFAULT GETDATE(),
    avatar VARCHAR(500),
    status BIT DEFAULT 1,
    role INT NOT NULL DEFAULT 0, -- 0: User, 1: Admin
    otp VARCHAR(10),
    otp_expiry DATETIME2,
    CONSTRAINT CHK_User_Email CHECK (email LIKE '%@%'),
    CONSTRAINT CHK_User_Role CHECK (role IN (0, 1))
);
GO

-- =============================================
-- 2. BẢNG ADDRESS - Địa chỉ giao hàng của người dùng (1-n với User)
-- =============================================
CREATE TABLE address (
    address_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    customer_name NVARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address NVARCHAR(300) NOT NULL,
    province_id INT,
    province_name NVARCHAR(100) NOT NULL,
    district_id INT,
    district_name NVARCHAR(100) NOT NULL,
    ward_id INT,
    ward_name NVARCHAR(100) NOT NULL,
    CONSTRAINT FK_Address_User FOREIGN KEY (user_id) REFERENCES [User](user_id) ON DELETE CASCADE
);
GO

-- =============================================
-- 3. BẢNG CATEGORY - Danh mục sản phẩm (hỗ trợ cấu trúc cây)
-- =============================================
CREATE TABLE category (
    category_id INT IDENTITY(1,1) PRIMARY KEY,
    category_name NVARCHAR(100) NOT NULL UNIQUE,
    status BIT NOT NULL DEFAULT 1,
    parent_id INT NULL,
    CONSTRAINT FK_Category_Parent FOREIGN KEY (parent_id) REFERENCES category(category_id)
);
GO

-- =============================================
-- 4. BẢNG PRODUCT - Sản phẩm chính
-- =============================================
CREATE TABLE product (
    product_id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX),
    date_created DATETIME2 NOT NULL DEFAULT GETDATE(),
    status BIT DEFAULT 1,
    category_id INT NOT NULL,
    view_count INT DEFAULT 0,
    CONSTRAINT FK_Product_Category FOREIGN KEY (category_id) REFERENCES category(category_id)
);
GO

-- =============================================
-- 5. BẢNG COLORS - Màu sắc sản phẩm
-- =============================================
CREATE TABLE colors (
    color_id INT IDENTITY(1,1) PRIMARY KEY,
    color_name NVARCHAR(20) NOT NULL UNIQUE
);
GO

-- =============================================
-- 6. BẢNG SIZES - Kích thước sản phẩm
-- =============================================
CREATE TABLE sizes (
    size_id INT IDENTITY(1,1) PRIMARY KEY,
    size_name NVARCHAR(20) NOT NULL UNIQUE
);
GO

-- =============================================
-- 7. BẢNG PRODUCT_VARIAN - Biến thể sản phẩm (kết hợp Product, Color, Size)
-- =============================================
CREATE TABLE product_varian (
    product_variant_id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    size_id INT,
    color_id INT NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    price DECIMAL(18,2) NOT NULL,
    image_name VARCHAR(500),
    CONSTRAINT FK_ProductVariant_Product FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE CASCADE,
    CONSTRAINT FK_ProductVariant_Size FOREIGN KEY (size_id) REFERENCES sizes(size_id),
    CONSTRAINT FK_ProductVariant_Color FOREIGN KEY (color_id) REFERENCES colors(color_id),
    CONSTRAINT CHK_ProductVariant_Stock CHECK (stock >= 0),
    CONSTRAINT CHK_ProductVariant_Price CHECK (price >= 0)
);
GO

-- =============================================
-- 8. BẢNG CART - Giỏ hàng của người dùng (1-1 với User)
-- =============================================
CREATE TABLE cart (
    cart_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    CONSTRAINT FK_Cart_User FOREIGN KEY (user_id) REFERENCES [User](user_id) ON DELETE CASCADE
);
GO

-- =============================================
-- 9. BẢNG CART_DETAIL - Chi tiết giỏ hàng (n-n giữa Cart và ProductVariant)
-- =============================================
CREATE TABLE cart_detail (
    cart_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    cart_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    CONSTRAINT FK_CartDetail_Cart FOREIGN KEY (cart_id) REFERENCES cart(cart_id) ON DELETE CASCADE,
    CONSTRAINT FK_CartDetail_ProductVariant FOREIGN KEY (product_variant_id) REFERENCES product_varian(product_variant_id),
    CONSTRAINT CHK_CartDetail_Quantity CHECK (quantity > 0)
);
GO

-- =============================================
-- 10. BẢNG DISCOUNT - Mã giảm giá
-- =============================================
CREATE TABLE discount (
    discount_id INT IDENTITY(1,1) PRIMARY KEY,
    discount_code VARCHAR(50) NOT NULL UNIQUE,
    discount_percent FLOAT NOT NULL,
    min_order_amount FLOAT,
    max_discount_amount FLOAT,
    quantity_limit INT,
    start_date DATETIME2,
    end_date DATETIME2,
    status BIT DEFAULT 1,
    CONSTRAINT CHK_Discount_Percent CHECK (discount_percent >= 0 AND discount_percent <= 100),
    CONSTRAINT CHK_Discount_MinAmount CHECK (min_order_amount >= 0),
    CONSTRAINT CHK_Discount_MaxAmount CHECK (max_discount_amount >= 0)
);
GO

-- =============================================
-- 11. BẢNG ORDER - Đơn hàng
-- =============================================
CREATE TABLE [Order] (
    order_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    order_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    address NVARCHAR(255) NOT NULL,
    status INT NOT NULL DEFAULT 0, -- 0: Pending, 1: Processing, 2: Shipped, 3: Delivered, 4: Cancelled
    shipping_fee DECIMAL(18,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    payment_method VARCHAR(50) NOT NULL, -- COD, VNPAY, etc.
    payment_status INT NOT NULL DEFAULT 0, -- 0: Unpaid, 1: Paid
    discount_code VARCHAR(50),
    txn_ref VARCHAR(50),
    idempotency_key VARCHAR(100),
    CONSTRAINT FK_Order_User FOREIGN KEY (user_id) REFERENCES [User](user_id),
    CONSTRAINT CHK_Order_Status CHECK (status IN (0, 1, 2, 3, 4)),
    CONSTRAINT CHK_Order_PaymentStatus CHECK (payment_status IN (0, 1)),
    CONSTRAINT CHK_Order_TotalAmount CHECK (total_amount >= 0),
    CONSTRAINT CHK_Order_ShippingFee CHECK (shipping_fee >= 0),
    CONSTRAINT CHK_Order_DiscountAmount CHECK (discount_amount >= 0)
);
GO

-- Tạo unique index cho txn_ref chỉ khi NOT NULL (tránh lỗi duplicate NULL)
CREATE UNIQUE INDEX UQ_Order_TxnRef ON [Order](txn_ref) WHERE txn_ref IS NOT NULL;
GO

-- =============================================
-- 12. BẢNG ORDER_DETAIL - Chi tiết đơn hàng
-- =============================================
CREATE TABLE order_detail (
    order_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(18,2) NOT NULL,
    CONSTRAINT FK_OrderDetail_Order FOREIGN KEY (order_id) REFERENCES [Order](order_id) ON DELETE CASCADE,
    CONSTRAINT FK_OrderDetail_ProductVariant FOREIGN KEY (product_variant_id) REFERENCES product_varian(product_variant_id),
    CONSTRAINT CHK_OrderDetail_Quantity CHECK (quantity > 0),
    CONSTRAINT CHK_OrderDetail_Price CHECK (price >= 0)
);
GO

-- =============================================
-- 13. BẢNG REVIEW - Đánh giá sản phẩm (1-1 với OrderDetail)
-- =============================================
CREATE TABLE review (
    review_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    order_detail_id INT NOT NULL UNIQUE,
    rating INT NOT NULL,
    comment NVARCHAR(255) NOT NULL,
    review_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Review_User FOREIGN KEY (user_id) REFERENCES [User](user_id) ON DELETE CASCADE,
    CONSTRAINT FK_Review_OrderDetail FOREIGN KEY (order_detail_id) REFERENCES order_detail(order_detail_id),
    CONSTRAINT CHK_Review_Rating CHECK (rating >= 1 AND rating <= 5)
);
GO

-- =============================================
-- 14. BẢNG REVIEW_MEDIA - Media đính kèm đánh giá
-- =============================================
CREATE TABLE review_media (
    media_id INT IDENTITY(1,1) PRIMARY KEY,
    review_id INT NOT NULL,
    review_url VARCHAR(500),
    review_type VARCHAR(20), -- image, video
    CONSTRAINT FK_ReviewMedia_Review FOREIGN KEY (review_id) REFERENCES review(review_id) ON DELETE CASCADE
);
GO

-- =============================================
-- 15. BẢNG FAVORITE - Sản phẩm yêu thích (n-n giữa User và Product)
-- =============================================
CREATE TABLE favorite (
    favorite_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    product_id INT NOT NULL,
    CONSTRAINT FK_Favorite_User FOREIGN KEY (user_id) REFERENCES [User](user_id) ON DELETE CASCADE,
    CONSTRAINT FK_Favorite_Product FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE CASCADE,
    CONSTRAINT UQ_Favorite_UserProduct UNIQUE (user_id, product_id)
);
GO

-- =============================================
-- 16. BẢNG PROMOTIONS - Chương trình khuyến mãi
-- =============================================
CREATE TABLE promotions (
    id INT IDENTITY(1,1) PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    description NVARCHAR(MAX) NOT NULL,
    discount_amount FLOAT,
    start_date DATETIME2,
    end_date DATETIME2,
    status BIT DEFAULT 1,
    CONSTRAINT CHK_Promotions_DiscountAmount CHECK (discount_amount >= 0)
);
GO

-- =============================================
-- 17. BẢNG PRODUCT_PROMOTIONS - Liên kết sản phẩm với khuyến mãi (n-n)
-- =============================================
CREATE TABLE product_promotions (
    id INT IDENTITY(1,1) PRIMARY KEY,
    promotions_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    CONSTRAINT FK_ProductPromotions_Promotions FOREIGN KEY (promotions_id) REFERENCES promotions(id) ON DELETE CASCADE,
    CONSTRAINT FK_ProductPromotions_ProductVariant FOREIGN KEY (product_variant_id) REFERENCES product_varian(product_variant_id) ON DELETE CASCADE
);
GO

-- =============================================
-- 18. BẢNG PRODUCT_VIEWS - Lịch sử xem sản phẩm
-- =============================================
CREATE TABLE product_views (
    id INT IDENTITY(1,1) PRIMARY KEY,
    product_id INT NOT NULL,
    user_id INT,
    search_time DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_ProductViews_Product FOREIGN KEY (product_id) REFERENCES product(product_id) ON DELETE CASCADE,
    CONSTRAINT FK_ProductViews_User FOREIGN KEY (user_id) REFERENCES [User](user_id)
);
GO

-- =============================================
-- 19. BẢNG ORDER_RETURN_REQUEST - Yêu cầu trả hàng
-- =============================================
CREATE TABLE order_return_request (
    id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    user_id INT NOT NULL,
    reason NVARCHAR(100),
    image_urls TEXT,
    video_urls TEXT,
    status INT NOT NULL DEFAULT 0, -- 0: Pending, 1: Approved, 2: Rejected
    request_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_OrderReturn_Order FOREIGN KEY (order_id) REFERENCES [Order](order_id),
    CONSTRAINT FK_OrderReturn_User FOREIGN KEY (user_id) REFERENCES [User](user_id),
    CONSTRAINT CHK_OrderReturn_Status CHECK (status IN (0, 1, 2))
);
GO

-- =============================================
-- TẠO INDEX ĐỂ TỐI ƯU HIỆU SUẤT
-- =============================================
CREATE INDEX IX_Address_UserId ON address(user_id);
CREATE INDEX IX_Product_CategoryId ON product(category_id);
CREATE INDEX IX_Product_Status ON product(status);
CREATE INDEX IX_ProductVariant_ProductId ON product_varian(product_id);
CREATE INDEX IX_Cart_UserId ON cart(user_id);
CREATE INDEX IX_CartDetail_CartId ON cart_detail(cart_id);
CREATE INDEX IX_Order_UserId ON [Order](user_id);
CREATE INDEX IX_Order_Status ON [Order](status);
CREATE INDEX IX_Order_OrderDate ON [Order](order_date);
CREATE INDEX IX_OrderDetail_OrderId ON order_detail(order_id);
CREATE INDEX IX_Review_UserId ON review(user_id);
CREATE INDEX IX_Favorite_UserId ON favorite(user_id);
CREATE INDEX IX_ProductViews_ProductId ON product_views(product_id);
CREATE INDEX IX_ProductViews_UserId ON product_views(user_id);
GO

PRINT 'Database structure created successfully!';
GO

-- =============================================
-- PHẦN 2: SINH DỮ LIỆU MẪU
-- =============================================

PRINT 'Starting data insertion...';
GO

-- =============================================
-- DỮ LIỆU MẪU: USER
-- =============================================
INSERT INTO [User] (full_name, email, password, date_created, avatar, status, role) VALUES
(N'Nguyễn Văn Admin', 'admin@fashionshop.com', '$2a$10$abcdefghijklmnopqrstuvwxyz123456', GETDATE(), 'avatar1.jpg', 1, 1),
(N'Trần Thị Hương', 'huong.tran@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz123456', GETDATE(), 'avatar2.jpg', 1, 0),
(N'Lê Văn Minh', 'minh.le@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz123456', GETDATE(), 'avatar3.jpg', 1, 0),
(N'Phạm Thị Lan', 'lan.pham@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz123456', GETDATE(), 'avatar4.jpg', 1, 0),
(N'Hoàng Văn Đức', 'duc.hoang@gmail.com', '$2a$10$abcdefghijklmnopqrstuvwxyz123456', GETDATE(), 'avatar5.jpg', 1, 0);
GO

-- =============================================
-- DỮ LIỆU MẪU: ADDRESS
-- =============================================
INSERT INTO address (user_id, customer_name, phone, address, province_id, province_name, district_id, district_name, ward_id, ward_name) VALUES
(2, N'Trần Thị Hương', '0901234567', N'123 Nguyễn Huệ', 1, N'Hồ Chí Minh', 1, N'Quận 1', 1, N'Phường Bến Nghé'),
(2, N'Trần Thị Hương', '0901234567', N'456 Lê Lợi', 1, N'Hồ Chí Minh', 3, N'Quận 3', 5, N'Phường 5'),
(3, N'Lê Văn Minh', '0912345678', N'789 Trần Hưng Đạo', 2, N'Hà Nội', 10, N'Quận Hoàn Kiếm', 15, N'Phường Hàng Bài'),
(4, N'Phạm Thị Lan', '0923456789', N'321 Hai Bà Trưng', 2, N'Hà Nội', 11, N'Quận Đống Đa', 20, N'Phường Láng Hạ'),
(5, N'Hoàng Văn Đức', '0934567890', N'654 Nguyễn Trãi', 3, N'Đà Nẵng', 20, N'Quận Hải Châu', 30, N'Phường Hải Châu 1');
GO

-- =============================================
-- DỮ LIỆU MẪU: CATEGORY
-- =============================================
INSERT INTO category (category_name, status, parent_id) VALUES
(N'Thời trang Nam', 1, NULL),
(N'Thời trang Nữ', 1, NULL),
(N'Phụ kiện', 1, NULL),
(N'Áo Nam', 1, 1),
(N'Quần Nam', 1, 1),
(N'Áo Nữ', 1, 2),
(N'Quần Nữ', 1, 2),
(N'Váy', 1, 2),
(N'Túi xách', 1, 3),
(N'Giày dép', 1, 3);
GO

-- =============================================
-- DỮ LIỆU MẪU: PRODUCT
-- =============================================
INSERT INTO product (name, description, date_created, status, category_id, view_count) VALUES
(N'Áo Sơ Mi Nam Trắng', N'Áo sơ mi nam trắng cao cấp, chất liệu cotton 100%', GETDATE(), 1, 4, 150),
(N'Áo Thun Nam Basic', N'Áo thun nam basic, form rộng thoải mái', GETDATE(), 1, 4, 200),
(N'Quần Jean Nam Slim Fit', N'Quần jean nam slim fit, co giãn nhẹ', GETDATE(), 1, 5, 180),
(N'Áo Kiểu Nữ Hoa Nhí', N'Áo kiểu nữ họa tiết hoa nhí, phong cách vintage', GETDATE(), 1, 6, 220),
(N'Váy Maxi Dài', N'Váy maxi dài thanh lịch, phù hợp dự tiệc', GETDATE(), 1, 8, 190),
(N'Quần Tây Nữ', N'Quần tây nữ công sở, form đứng dáng', GETDATE(), 1, 7, 160),
(N'Túi Xách Da Nữ', N'Túi xách da nữ cao cấp, thiết kế sang trọng', GETDATE(), 1, 9, 300),
(N'Giày Sneaker Nam', N'Giày sneaker nam thể thao, đế êm', GETDATE(), 1, 10, 250),
(N'Áo Khoác Jean Nam', N'Áo khoác jean nam phong cách Hàn Quốc', GETDATE(), 1, 4, 170),
(N'Đầm Công Sở Nữ', N'Đầm công sở nữ thanh lịch, chất liệu thoáng mát', GETDATE(), 1, 8, 210);
GO

-- =============================================
-- DỮ LIỆU MẪU: COLORS
-- =============================================
INSERT INTO colors (color_name) VALUES
(N'Trắng'),
(N'Đen'),
(N'Xanh Navy'),
(N'Xám'),
(N'Đỏ'),
(N'Hồng'),
(N'Vàng'),
(N'Xanh Lá'),
(N'Nâu'),
(N'Be');
GO

-- =============================================
-- DỮ LIỆU MẪU: SIZES
-- =============================================
INSERT INTO sizes (size_name) VALUES
(N'S'),
(N'M'),
(N'L'),
(N'XL'),
(N'XXL'),
(N'Free Size');
GO

-- =============================================
-- DỮ LIỆU MẪU: PRODUCT_VARIAN
-- =============================================
INSERT INTO product_varian (product_id, size_id, color_id, stock, price, image_name) VALUES
-- Áo Sơ Mi Nam Trắng
(1, 2, 1, 50, 299000, 'ao-so-mi-trang-m.jpg'),
(1, 3, 1, 45, 299000, 'ao-so-mi-trang-l.jpg'),
(1, 4, 1, 30, 299000, 'ao-so-mi-trang-xl.jpg'),
-- Áo Thun Nam Basic
(2, 2, 2, 100, 199000, 'ao-thun-den-m.jpg'),
(2, 3, 2, 80, 199000, 'ao-thun-den-l.jpg'),
(2, 2, 1, 90, 199000, 'ao-thun-trang-m.jpg'),
-- Quần Jean Nam
(3, 2, 3, 60, 450000, 'quan-jean-navy-m.jpg'),
(3, 3, 3, 55, 450000, 'quan-jean-navy-l.jpg'),
(3, 4, 3, 40, 450000, 'quan-jean-navy-xl.jpg'),
-- Áo Kiểu Nữ
(4, 1, 6, 70, 350000, 'ao-kieu-hong-s.jpg'),
(4, 2, 6, 65, 350000, 'ao-kieu-hong-m.jpg'),
-- Váy Maxi
(5, 2, 5, 40, 550000, 'vay-maxi-do-m.jpg'),
(5, 3, 5, 35, 550000, 'vay-maxi-do-l.jpg'),
-- Quần Tây Nữ
(6, 2, 2, 50, 380000, 'quan-tay-den-m.jpg'),
(6, 3, 2, 45, 380000, 'quan-tay-den-l.jpg'),
-- Túi Xách
(7, 6, 9, 25, 890000, 'tui-xach-nau.jpg'),
(7, 6, 2, 20, 890000, 'tui-xach-den.jpg'),
-- Giày Sneaker
(8, 2, 1, 30, 650000, 'giay-sneaker-trang-m.jpg'),
(8, 3, 2, 28, 650000, 'giay-sneaker-den-l.jpg'),
-- Áo Khoác Jean
(9, 2, 3, 35, 520000, 'ao-khoac-jean-navy-m.jpg'),
(9, 3, 3, 32, 520000, 'ao-khoac-jean-navy-l.jpg'),
-- Đầm Công Sở
(10, 2, 2, 40, 480000, 'dam-cong-so-den-m.jpg'),
(10, 3, 4, 38, 480000, 'dam-cong-so-xam-l.jpg');
GO

-- =============================================
-- DỮ LIỆU MẪU: CART
-- =============================================
INSERT INTO cart (user_id) VALUES
(2),
(3),
(4),
(5);
GO

-- =============================================
-- DỮ LIỆU MẪU: CART_DETAIL
-- =============================================
INSERT INTO cart_detail (cart_id, product_variant_id, quantity) VALUES
(1, 1, 2),
(1, 4, 1),
(2, 7, 1),
(2, 10, 2),
(3, 16, 1),
(4, 18, 1),
(4, 20, 1);
GO

-- =============================================
-- DỮ LIỆU MẪU: DISCOUNT
-- =============================================
INSERT INTO discount (discount_code, discount_percent, min_order_amount, max_discount_amount, quantity_limit, start_date, end_date, status) VALUES
('SUMMER2024', 15, 500000, 200000, 100, '2024-06-01', '2024-08-31', 1),
('NEWUSER', 20, 300000, 150000, 50, '2024-01-01', '2024-12-31', 1),
('FLASH50', 50, 1000000, 500000, 20, '2024-07-15', '2024-07-20', 1),
('WELCOME10', 10, 200000, 100000, 200, '2024-01-01', '2024-12-31', 1),
('VIP30', 30, 2000000, 600000, 30, '2024-01-01', '2024-12-31', 1);
GO

-- =============================================
-- DỮ LIỆU MẪU: ORDER
-- =============================================
INSERT INTO [Order] (user_id, total_amount, order_date, address, status, shipping_fee, discount_amount, payment_method, payment_status, discount_code, txn_ref) VALUES
(2, 598000, DATEADD(DAY, -10, GETDATE()), N'123 Nguyễn Huệ, Phường Bến Nghé, Quận 1, Hồ Chí Minh', 3, 30000, 0, 'COD', 1, NULL, NULL),
(3, 450000, DATEADD(DAY, -8, GETDATE()), N'789 Trần Hưng Đạo, Phường Hàng Bài, Quận Hoàn Kiếm, Hà Nội', 3, 35000, 67500, 'VNPAY', 1, 'SUMMER2024', 'TXN001'),
(4, 890000, DATEADD(DAY, -5, GETDATE()), N'321 Hai Bà Trưng, Phường Láng Hạ, Quận Đống Đa, Hà Nội', 2, 30000, 0, 'COD', 0, NULL, NULL),
(5, 1300000, DATEADD(DAY, -3, GETDATE()), N'654 Nguyễn Trãi, Phường Hải Châu 1, Quận Hải Châu, Đà Nẵng', 1, 40000, 195000, 'VNPAY', 1, 'SUMMER2024', 'TXN002'),
(2, 480000, DATEADD(DAY, -1, GETDATE()), N'456 Lê Lợi, Phường 5, Quận 3, Hồ Chí Minh', 0, 30000, 0, 'COD', 0, NULL, NULL);
GO

-- =============================================
-- DỮ LIỆU MẪU: ORDER_DETAIL
-- =============================================
INSERT INTO order_detail (order_id, product_variant_id, quantity, price) VALUES
-- Order 1
(1, 1, 2, 299000),
-- Order 2
(2, 7, 1, 450000),
-- Order 3
(3, 16, 1, 890000),
-- Order 4
(4, 18, 2, 650000),
-- Order 5
(5, 22, 1, 480000);
GO

-- =============================================
-- DỮ LIỆU MẪU: REVIEW
-- =============================================
INSERT INTO review (user_id, order_detail_id, rating, comment, review_date) VALUES
(2, 1, 5, N'Sản phẩm rất đẹp, chất lượng tốt, giao hàng nhanh!', DATEADD(DAY, -5, GETDATE())),
(3, 2, 4, N'Quần jean đẹp, vừa vặn. Giá hơi cao nhưng chất lượng xứng đáng.', DATEADD(DAY, -4, GETDATE())),
(4, 3, 5, N'Túi xách sang trọng, da thật, rất hài lòng!', DATEADD(DAY, -2, GETDATE()));
GO

-- =============================================
-- DỮ LIỆU MẪU: REVIEW_MEDIA
-- =============================================
INSERT INTO review_media (review_id, review_url, review_type) VALUES
(1, 'review1_img1.jpg', 'image'),
(1, 'review1_img2.jpg', 'image'),
(2, 'review2_img1.jpg', 'image'),
(3, 'review3_img1.jpg', 'image'),
(3, 'review3_video1.mp4', 'video');
GO

-- =============================================
-- DỮ LIỆU MẪU: FAVORITE
-- =============================================
INSERT INTO favorite (user_id, product_id) VALUES
(2, 1),
(2, 5),
(2, 7),
(3, 3),
(3, 8),
(4, 7),
(4, 10),
(5, 2),
(5, 9);
GO

-- =============================================
-- DỮ LIỆU MẪU: PROMOTIONS
-- =============================================
INSERT INTO promotions (code, description, discount_amount, start_date, end_date, status) VALUES
('PROMO2024', N'Khuyến mãi mùa hè 2024 - Giảm giá đặc biệt cho các sản phẩm thời trang', 100000, '2024-06-01', '2024-08-31', 1),
('FLASHSALE', N'Flash Sale cuối tuần - Giảm ngay 50%', 250000, '2024-07-20', '2024-07-22', 1),
('NEWYEAR', N'Khuyến mãi năm mới - Mua 1 tặng 1', 150000, '2024-01-01', '2024-01-15', 0);
GO

-- =============================================
-- DỮ LIỆU MẪU: PRODUCT_PROMOTIONS
-- =============================================
INSERT INTO product_promotions (promotions_id, product_variant_id) VALUES
(1, 1),
(1, 2),
(1, 3),
(1, 10),
(1, 11),
(2, 16),
(2, 17),
(2, 18),
(2, 19);
GO

-- =============================================
-- DỮ LIỆU MẪU: PRODUCT_VIEWS
-- =============================================
INSERT INTO product_views (product_id, user_id, search_time) VALUES
(1, 2, DATEADD(HOUR, -2, GETDATE())),
(1, 3, DATEADD(HOUR, -5, GETDATE())),
(2, 2, DATEADD(HOUR, -1, GETDATE())),
(3, 3, DATEADD(HOUR, -3, GETDATE())),
(5, 4, DATEADD(HOUR, -4, GETDATE())),
(7, 2, DATEADD(HOUR, -6, GETDATE())),
(7, 4, DATEADD(HOUR, -7, GETDATE())),
(7, 5, DATEADD(HOUR, -8, GETDATE())),
(8, 3, DATEADD(HOUR, -9, GETDATE())),
(10, 4, DATEADD(HOUR, -10, GETDATE()));
GO

-- =============================================
-- DỮ LIỆU MẪU: ORDER_RETURN_REQUEST
-- =============================================
INSERT INTO order_return_request (order_id, user_id, reason, image_urls, video_urls, status, request_date) VALUES
(3, 4, N'Sản phẩm không đúng màu như hình', 'return1_img1.jpg,return1_img2.jpg', NULL, 0, DATEADD(DAY, -2, GETDATE())),
(1, 2, N'Sản phẩm bị lỗi đường may', 'return2_img1.jpg', 'return2_video1.mp4', 1, DATEADD(DAY, -3, GETDATE()));
GO

PRINT 'Data insertion completed successfully!';
GO

-- =============================================
-- KIỂM TRA DỮ LIỆU
-- =============================================
PRINT '========================================';
PRINT 'DATABASE SUMMARY';
PRINT '========================================';

SELECT 'Users' AS TableName, COUNT(*) AS RecordCount FROM [User]
UNION ALL
SELECT 'Addresses', COUNT(*) FROM address
UNION ALL
SELECT 'Categories', COUNT(*) FROM category
UNION ALL
SELECT 'Products', COUNT(*) FROM product
UNION ALL
SELECT 'Colors', COUNT(*) FROM colors
UNION ALL
SELECT 'Sizes', COUNT(*) FROM sizes
UNION ALL
SELECT 'Product Variants', COUNT(*) FROM product_varian
UNION ALL
SELECT 'Carts', COUNT(*) FROM cart
UNION ALL
SELECT 'Cart Details', COUNT(*) FROM cart_detail
UNION ALL
SELECT 'Discounts', COUNT(*) FROM discount
UNION ALL
SELECT 'Orders', COUNT(*) FROM [Order]
UNION ALL
SELECT 'Order Details', COUNT(*) FROM order_detail
UNION ALL
SELECT 'Reviews', COUNT(*) FROM review
UNION ALL
SELECT 'Review Media', COUNT(*) FROM review_media
UNION ALL
SELECT 'Favorites', COUNT(*) FROM favorite
UNION ALL
SELECT 'Promotions', COUNT(*) FROM promotions
UNION ALL
SELECT 'Product Promotions', COUNT(*) FROM product_promotions
UNION ALL
SELECT 'Product Views', COUNT(*) FROM product_views
UNION ALL
SELECT 'Order Returns', COUNT(*) FROM order_return_request;
GO

PRINT '========================================';
PRINT 'DATABASE CREATION COMPLETED!';
PRINT 'Database: FashionShopDB';
PRINT 'Total Tables: 19';
PRINT 'Ready to use with SQL Server Management Studio';
PRINT '========================================';
GO
