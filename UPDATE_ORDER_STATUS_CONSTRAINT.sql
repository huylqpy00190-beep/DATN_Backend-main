-- Find and drop existing CHECK constraint on order_status
DECLARE @ConstraintName NVARCHAR(200);
SELECT @ConstraintName = name 
FROM sys.check_constraints 
WHERE parent_object_id = OBJECT_ID('orders') 
  AND COL_NAME(parent_object_id, parent_column_id) = 'order_status';

IF @ConstraintName IS NOT NULL
BEGIN
    EXEC('ALTER TABLE orders DROP CONSTRAINT ' + @ConstraintName);
    PRINT 'Dropped constraint: ' + @ConstraintName;
END
GO

-- Add new CHECK constraint allowing all status values
ALTER TABLE orders 
ADD CONSTRAINT CK_orders_order_status_new
CHECK (order_status IN ('PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPING', 'DELIVERED', 'CANCELLED', 'RETURNED'));
GO

-- Update order #18 to DELIVERED status
UPDATE orders 
SET order_status = 'DELIVERED'
WHERE order_id = 18;
GO

-- Verify the update
SELECT order_id, order_status 
FROM orders 
WHERE order_id = 18;
GO
