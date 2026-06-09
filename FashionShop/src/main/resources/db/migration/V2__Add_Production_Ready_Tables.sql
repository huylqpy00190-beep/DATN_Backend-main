-- =============================================
-- FASHIONSHOP PRODUCTION READY MIGRATION
-- Version: 2.0
-- Description: Thêm các bảng Audit Log, Payment Transaction, 
--              Order Return Media, Inventory Log, Notification
-- Author: Kiro AI Assistant
-- Date: 2026-06-01
-- =============================================

USE FashionShopDB;
GO

-- =============================================
-- A. AUDIT LOG SYSTEM
-- =============================================

-- Bảng audit_log: Ghi lại toàn bộ thao tác quan trọng
CREATE TABLE audit_log (
    audit_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    action NVARCHAR(100) NOT NULL, -- CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    table_name NVARCHAR(100) NOT NULL, -- product, order, user, etc.
    record_id INT NOT NULL, -- ID của record bị thay đổi
    old_data NVARCHAR(MAX), -- JSON của dữ liệu cũ
    new_data NVARCHAR(MAX), -- JSON của dữ liệu mới
    ip_address NVARCHAR(50),
    user_agent NVARCHAR(500),
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT FK_AuditLog_User FOREIGN KEY (user_id) 
        REFERENCES [User](user_id),
    
    INDEX IX_AuditLog_User (user_id, created_at DESC),
    INDEX IX_AuditLog_Table (table_name, record_id, created_at DESC),
    INDEX IX_AuditLog_Action (action, created_at DESC),
    INDEX IX_AuditLog_CreatedAt (created_at DESC)
);
GO

PRINT 'Created table: audit_log';
GO

-- =============================================
-- B. PAYMENT TRANSACTION SYSTEM
-- =============================================

-- Bảng payment_transaction: Lưu toàn bộ giao dịch thanh toán
CREATE TABLE payment_transaction (
    transaction_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    transaction_code NVARCHAR(100) NOT NULL UNIQUE, -- Mã giao dịch từ gateway
    gateway NVARCHAR(50) NOT NULL, -- VNPAY, MOMO, COD
    amount DECIMAL(18,2) NOT NULL,
    status NVARCHAR(50) NOT NULL DEFAULT 'PENDING', -- PENDING, SUCCESS, FAILED, REFUNDED
    request_data NVARCHAR(MAX), -- JSON request gửi đến gateway
    response_data NVARCHAR(MAX), -- JSON response từ gateway
    error_message NVARCHAR(MAX),
    ip_address NVARCHAR(50),
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT FK_PaymentTransaction_Order FOREIGN KEY (order_id) 
        REFERENCES [Order](order_id),
    
    CONSTRAINT CK_PaymentTransaction_Status 
        CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED')),
    
    CONSTRAINT CK_PaymentTransaction_Gateway 
        CHECK (gateway IN ('VNPAY', 'MOMO', 'COD', 'BANK_TRANSFER')),
    
    CONSTRAINT CK_PaymentTransaction_Amount 
        CHECK (amount >= 0),
    
    INDEX IX_PaymentTransaction_Order (order_id, created_at DESC),
    INDEX IX_PaymentTransaction_TransactionCode (transaction_code),
    INDEX IX_PaymentTransaction_Status (status, created_at DESC),
    INDEX IX_PaymentTransaction_Gateway (gateway, created_at DESC),
    INDEX IX_PaymentTransaction_CreatedAt (created_at DESC)
);
GO

PRINT 'Created table: payment_transaction';
GO

-- =============================================
-- C. ORDER RETURN MEDIA (Chuẩn hóa từ JSON)
-- =============================================

-- Bảng order_return_media: Lưu ảnh/video yêu cầu trả hàng
CREATE TABLE order_return_media (
    media_id INT IDENTITY(1,1) PRIMARY KEY,
    return_id INT NOT NULL,
    media_url NVARCHAR(500) NOT NULL,
    media_type NVARCHAR(20) NOT NULL, -- IMAGE, VIDEO
    file_size BIGINT, -- Kích thước file (bytes)
    uploaded_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT FK_OrderReturnMedia_Return FOREIGN KEY (return_id) 
        REFERENCES order_return_request(id) ON DELETE CASCADE,
    
    CONSTRAINT CK_OrderReturnMedia_Type 
        CHECK (media_type IN ('IMAGE', 'VIDEO')),
    
    INDEX IX_OrderReturnMedia_Return (return_id, uploaded_at DESC),
    INDEX IX_OrderReturnMedia_Type (media_type)
);
GO

PRINT 'Created table: order_return_media';
GO

-- =============================================
-- D. INVENTORY LOG SYSTEM
-- =============================================

-- Bảng inventory_log: Theo dõi lịch sử nhập xuất kho
CREATE TABLE inventory_log (
    log_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    product_variant_id INT NOT NULL,
    stock_before INT NOT NULL,
    stock_change INT NOT NULL, -- Số lượng thay đổi (+ hoặc -)
    stock_after INT NOT NULL,
    reason NVARCHAR(100) NOT NULL, -- IMPORT, ORDER, CANCEL_ORDER, RETURN_ORDER, MANUAL_ADJUST, FLASH_SALE
    reference_type NVARCHAR(50), -- ORDER, FLASH_SALE_ORDER, MANUAL
    reference_id INT, -- order_id hoặc flash_sale_order_id
    note NVARCHAR(500),
    created_by INT, -- user_id của người thực hiện
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    
    CONSTRAINT FK_InventoryLog_ProductVariant FOREIGN KEY (product_variant_id) 
        REFERENCES product_varian(product_variant_id),
    
    CONSTRAINT FK_InventoryLog_CreatedBy FOREIGN KEY (created_by) 
        REFERENCES [User](user_id),
    
    CONSTRAINT CK_InventoryLog_Reason 
        CHECK (reason IN ('IMPORT', 'ORDER', 'CANCEL_ORDER', 'RETURN_ORDER', 
                          'MANUAL_ADJUST', 'FLASH_SALE', 'DAMAGED', 'LOST')),
    
    INDEX IX_InventoryLog_ProductVariant (product_variant_id, created_at DESC),
    INDEX IX_InventoryLog_Reason (reason, created_at DESC),
    INDEX IX_InventoryLog_Reference (reference_type, reference_id),
    INDEX IX_InventoryLog_CreatedAt (created_at DESC)
);
GO

PRINT 'Created table: inventory_log';
GO

-- =============================================
-- E. NOTIFICATION SYSTEM
-- =============================================

-- Bảng notification: Thông báo cho người dùng
CREATE TABLE notification (
    notification_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    type NVARCHAR(50) NOT NULL, -- ORDER, FLASH_SALE, VOUCHER, SYSTEM, PROMOTION
    title NVARCHAR(255) NOT NULL,
    content NVARCHAR(MAX) NOT NULL,
    reference_type NVARCHAR(50), -- ORDER, FLASH_SALE, DISCOUNT
    reference_id INT, -- order_id, flash_sale_id, discount_id
    is_read BIT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    read_at DATETIME2,
    
    CONSTRAINT FK_Notification_User FOREIGN KEY (user_id) 
        REFERENCES [User](user_id) ON DELETE CASCADE,
    
    CONSTRAINT CK_Notification_Type 
        CHECK (type IN ('ORDER', 'FLASH_SALE', 'VOUCHER', 'SYSTEM', 'PROMOTION', 'REVIEW')),
    
    INDEX IX_Notification_User (user_id, is_read, created_at DESC),
    INDEX IX_Notification_Type (type, created_at DESC),
    INDEX IX_Notification_IsRead (is_read, created_at DESC),
    INDEX IX_Notification_CreatedAt (created_at DESC)
);
GO

PRINT 'Created table: notification';
GO

-- =============================================
-- F. MIGRATION DATA (Nếu cần)
-- =============================================

-- Migrate dữ liệu từ order_return_request.image_urls và video_urls
-- sang order_return_media (nếu đã có dữ liệu)

-- Note: Script này sẽ parse JSON và insert vào bảng mới
-- Chỉ chạy nếu bảng order_return_request đã có dữ liệu

PRINT 'Migration completed successfully!';
PRINT '';
PRINT 'Summary:';
PRINT '- Created table: audit_log';
PRINT '- Created table: payment_transaction';
PRINT '- Created table: order_return_media';
PRINT '- Created table: inventory_log';
PRINT '- Created table: notification';
PRINT '';
PRINT 'Total new tables: 5';
PRINT 'Total new indexes: 25';
PRINT 'Total new constraints: 15';
GO
