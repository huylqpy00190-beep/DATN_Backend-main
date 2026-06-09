-- =====================================================
-- FLASH SALE SYSTEM - DATABASE SCHEMA
-- =====================================================
-- Tạo bảng Flash Sale Campaign
-- =====================================================

CREATE TABLE flash_sale (
    flash_sale_id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(255) NOT NULL,
    description NVARCHAR(MAX),
    start_time DATETIME2 NOT NULL,
    end_time DATETIME2 NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'UPCOMING',
    -- UPCOMING, ACTIVE, ENDED, SOLD_OUT, CANCELLED
    banner_image VARCHAR(500),
    is_enabled BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    created_by INT,
    updated_by INT,
    CONSTRAINT FK_flash_sale_created_by FOREIGN KEY (created_by) REFERENCES [User](user_id),
    CONSTRAINT FK_flash_sale_updated_by FOREIGN KEY (updated_by) REFERENCES [User](user_id),
    CONSTRAINT CHK_flash_sale_time CHECK (end_time > start_time)
);

-- =====================================================
-- Tạo bảng Flash Sale Product
-- =====================================================

CREATE TABLE flash_sale_product (
    flash_sale_product_id INT IDENTITY(1,1) PRIMARY KEY,
    flash_sale_id INT NOT NULL,
    product_variant_id INT NOT NULL,
    original_price DECIMAL(18,2) NOT NULL,
    flash_sale_price DECIMAL(18,2) NOT NULL,
    discount_percent DECIMAL(5,2) NOT NULL,
    total_quantity INT NOT NULL,
    remaining_quantity INT NOT NULL,
    sold_quantity INT NOT NULL DEFAULT 0,
    max_quantity_per_user INT NOT NULL DEFAULT 5,
    display_order INT NOT NULL DEFAULT 0,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_flash_sale_product_flash_sale FOREIGN KEY (flash_sale_id) REFERENCES flash_sale(flash_sale_id) ON DELETE CASCADE,
    CONSTRAINT FK_flash_sale_product_variant FOREIGN KEY (product_variant_id) REFERENCES product_variant(product_variant_id),
    CONSTRAINT CHK_flash_sale_price CHECK (flash_sale_price < original_price),
    CONSTRAINT CHK_flash_sale_quantity CHECK (remaining_quantity >= 0 AND remaining_quantity <= total_quantity),
    CONSTRAINT CHK_flash_sale_sold CHECK (sold_quantity >= 0 AND sold_quantity <= total_quantity),
    CONSTRAINT UQ_flash_sale_product UNIQUE (flash_sale_id, product_variant_id)
);

-- =====================================================
-- Tạo bảng Flash Sale Order (tracking)
-- =====================================================

CREATE TABLE flash_sale_order (
    flash_sale_order_id INT IDENTITY(1,1) PRIMARY KEY,
    order_id INT NOT NULL,
    flash_sale_id INT NOT NULL,
    flash_sale_product_id INT NOT NULL,
    user_id INT NOT NULL,
    quantity INT NOT NULL,
    flash_sale_price DECIMAL(18,2) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    -- PENDING, CONFIRMED, CANCELLED, REFUNDED
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_flash_sale_order_order FOREIGN KEY (order_id) REFERENCES [Order](order_id),
    CONSTRAINT FK_flash_sale_order_flash_sale FOREIGN KEY (flash_sale_id) REFERENCES flash_sale(flash_sale_id),
    CONSTRAINT FK_flash_sale_order_product FOREIGN KEY (flash_sale_product_id) REFERENCES flash_sale_product(flash_sale_product_id),
    CONSTRAINT FK_flash_sale_order_user FOREIGN KEY (user_id) REFERENCES [User](user_id),
    CONSTRAINT CHK_flash_sale_order_quantity CHECK (quantity > 0)
);

-- =====================================================
-- Tạo bảng Flash Sale User Purchase Limit
-- =====================================================

CREATE TABLE flash_sale_user_purchase (
    flash_sale_user_purchase_id INT IDENTITY(1,1) PRIMARY KEY,
    flash_sale_id INT NOT NULL,
    flash_sale_product_id INT NOT NULL,
    user_id INT NOT NULL,
    purchased_quantity INT NOT NULL DEFAULT 0,
    last_purchase_at DATETIME2,
    CONSTRAINT FK_flash_sale_user_purchase_flash_sale FOREIGN KEY (flash_sale_id) REFERENCES flash_sale(flash_sale_id) ON DELETE CASCADE,
    CONSTRAINT FK_flash_sale_user_purchase_product FOREIGN KEY (flash_sale_product_id) REFERENCES flash_sale_product(flash_sale_product_id),
    CONSTRAINT FK_flash_sale_user_purchase_user FOREIGN KEY (user_id) REFERENCES [User](user_id),
    CONSTRAINT UQ_flash_sale_user_purchase UNIQUE (flash_sale_id, flash_sale_product_id, user_id)
);

-- =====================================================
-- Indexes for Performance
-- =====================================================

-- Flash Sale indexes
CREATE INDEX IDX_flash_sale_status ON flash_sale(status);
CREATE INDEX IDX_flash_sale_time ON flash_sale(start_time, end_time);
CREATE INDEX IDX_flash_sale_enabled ON flash_sale(is_enabled);

-- Flash Sale Product indexes
CREATE INDEX IDX_flash_sale_product_flash_sale ON flash_sale_product(flash_sale_id);
CREATE INDEX IDX_flash_sale_product_variant ON flash_sale_product(product_variant_id);
CREATE INDEX IDX_flash_sale_product_active ON flash_sale_product(is_active);
CREATE INDEX IDX_flash_sale_product_remaining ON flash_sale_product(remaining_quantity);

-- Flash Sale Order indexes
CREATE INDEX IDX_flash_sale_order_order ON flash_sale_order(order_id);
CREATE INDEX IDX_flash_sale_order_flash_sale ON flash_sale_order(flash_sale_id);
CREATE INDEX IDX_flash_sale_order_user ON flash_sale_order(user_id);
CREATE INDEX IDX_flash_sale_order_status ON flash_sale_order(status);

-- Flash Sale User Purchase indexes
CREATE INDEX IDX_flash_sale_user_purchase_user ON flash_sale_user_purchase(user_id);
CREATE INDEX IDX_flash_sale_user_purchase_flash_sale ON flash_sale_user_purchase(flash_sale_id);

-- =====================================================
-- Stored Procedure: Atomic Inventory Update
-- =====================================================

CREATE PROCEDURE sp_purchase_flash_sale_product
    @flash_sale_product_id INT,
    @user_id INT,
    @quantity INT,
    @result INT OUTPUT,
    @message NVARCHAR(255) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;
    
    BEGIN TRANSACTION;
    
    BEGIN TRY
        DECLARE @remaining_quantity INT;
        DECLARE @max_quantity_per_user INT;
        DECLARE @current_user_quantity INT;
        DECLARE @flash_sale_id INT;
        DECLARE @flash_sale_status VARCHAR(20);
        
        -- Lock row for update
        SELECT 
            @remaining_quantity = remaining_quantity,
            @max_quantity_per_user = max_quantity_per_user,
            @flash_sale_id = flash_sale_id
        FROM flash_sale_product WITH (UPDLOCK, ROWLOCK)
        WHERE flash_sale_product_id = @flash_sale_product_id;
        
        -- Check flash sale status
        SELECT @flash_sale_status = status
        FROM flash_sale
        WHERE flash_sale_id = @flash_sale_id;
        
        IF @flash_sale_status != 'ACTIVE'
        BEGIN
            SET @result = 0;
            SET @message = N'Flash sale không còn hoạt động';
            ROLLBACK TRANSACTION;
            RETURN;
        END
        
        -- Check remaining quantity
        IF @remaining_quantity < @quantity
        BEGIN
            SET @result = 0;
            SET @message = N'Sản phẩm đã hết hàng';
            ROLLBACK TRANSACTION;
            RETURN;
        END
        
        -- Check user purchase limit
        SELECT @current_user_quantity = ISNULL(purchased_quantity, 0)
        FROM flash_sale_user_purchase
        WHERE flash_sale_product_id = @flash_sale_product_id 
          AND user_id = @user_id;
        
        IF (@current_user_quantity + @quantity) > @max_quantity_per_user
        BEGIN
            SET @result = 0;
            SET @message = N'Vượt quá giới hạn mua hàng';
            ROLLBACK TRANSACTION;
            RETURN;
        END
        
        -- Update inventory (atomic)
        UPDATE flash_sale_product
        SET 
            remaining_quantity = remaining_quantity - @quantity,
            sold_quantity = sold_quantity + @quantity,
            updated_at = GETDATE()
        WHERE flash_sale_product_id = @flash_sale_product_id
          AND remaining_quantity >= @quantity;
        
        IF @@ROWCOUNT = 0
        BEGIN
            SET @result = 0;
            SET @message = N'Không thể cập nhật inventory';
            ROLLBACK TRANSACTION;
            RETURN;
        END
        
        -- Update user purchase tracking
        IF EXISTS (
            SELECT 1 FROM flash_sale_user_purchase 
            WHERE flash_sale_product_id = @flash_sale_product_id 
              AND user_id = @user_id
        )
        BEGIN
            UPDATE flash_sale_user_purchase
            SET 
                purchased_quantity = purchased_quantity + @quantity,
                last_purchase_at = GETDATE()
            WHERE flash_sale_product_id = @flash_sale_product_id 
              AND user_id = @user_id;
        END
        ELSE
        BEGIN
            INSERT INTO flash_sale_user_purchase (
                flash_sale_id, 
                flash_sale_product_id, 
                user_id, 
                purchased_quantity, 
                last_purchase_at
            )
            VALUES (
                @flash_sale_id, 
                @flash_sale_product_id, 
                @user_id, 
                @quantity, 
                GETDATE()
            );
        END
        
        COMMIT TRANSACTION;
        
        SET @result = 1;
        SET @message = N'Thành công';
        
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0
            ROLLBACK TRANSACTION;
            
        SET @result = 0;
        SET @message = ERROR_MESSAGE();
    END CATCH
END;
GO

-- =====================================================
-- Trigger: Auto update Flash Sale status
-- =====================================================

CREATE TRIGGER trg_update_flash_sale_status
ON flash_sale
AFTER INSERT, UPDATE
AS
BEGIN
    SET NOCOUNT ON;
    
    UPDATE fs
    SET status = CASE
        WHEN GETDATE() < fs.start_time THEN 'UPCOMING'
        WHEN GETDATE() BETWEEN fs.start_time AND fs.end_time THEN 'ACTIVE'
        WHEN GETDATE() > fs.end_time THEN 'ENDED'
        ELSE fs.status
    END
    FROM flash_sale fs
    INNER JOIN inserted i ON fs.flash_sale_id = i.flash_sale_id;
END;
GO

-- =====================================================
-- Sample Data (Optional)
-- =====================================================

-- Insert sample flash sale
INSERT INTO flash_sale (name, description, start_time, end_time, status, is_enabled)
VALUES (
    N'Flash Sale Cuối Tuần',
    N'Giảm giá sốc cuối tuần - Số lượng có hạn',
    DATEADD(HOUR, 1, GETDATE()),
    DATEADD(HOUR, 25, GETDATE()),
    'UPCOMING',
    1
);

PRINT 'Flash Sale System schema created successfully!';
GO
