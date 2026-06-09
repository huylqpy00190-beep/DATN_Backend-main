-- Thêm PAYOS vào CHECK constraint của bảng orders

-- Bước 1: Xem constraint hiện tại
SELECT 
    cc.name AS ConstraintName,
    cc.definition AS ConstraintDefinition
FROM sys.check_constraints cc
WHERE cc.name LIKE '%payment%'
  AND OBJECT_NAME(cc.parent_object_id) = 'orders';

-- Bước 2: Drop constraint cũ
ALTER TABLE orders
DROP CONSTRAINT CK__orders__payment___73BA3083;

-- Bước 3: Tạo lại constraint với PAYOS
ALTER TABLE orders
ADD CONSTRAINT CK_orders_payment_method
CHECK (payment_method IN ('COD', 'VNPAY', 'PAYOS', 'MOMO', 'BANK_TRANSFER'));

-- Kiểm tra lại
SELECT 
    cc.name AS ConstraintName,
    cc.definition AS ConstraintDefinition
FROM sys.check_constraints cc
WHERE OBJECT_NAME(cc.parent_object_id) = 'orders'
  AND cc.name LIKE '%payment%';
