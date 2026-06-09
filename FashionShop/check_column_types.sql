-- Script to check current column types
USE FashionShopDB1;
GO

PRINT '=== Checking Column Types ===';
PRINT '';

-- Check audit_logs.changed_by
PRINT 'audit_logs.changed_by:';
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    CHARACTER_MAXIMUM_LENGTH,
    NUMERIC_PRECISION,
    NUMERIC_SCALE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'audit_logs' AND COLUMN_NAME = 'changed_by';

PRINT '';

-- Check users.user_id
PRINT 'users.user_id:';
SELECT 
    COLUMN_NAME,
    DATA_TYPE,
    CHARACTER_MAXIMUM_LENGTH,
    NUMERIC_PRECISION,
    NUMERIC_SCALE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'users' AND COLUMN_NAME = 'user_id';

PRINT '';

-- Check existing foreign keys
PRINT 'Existing foreign keys on audit_logs:';
SELECT 
    fk.name AS constraint_name,
    OBJECT_NAME(fk.parent_object_id) AS from_table,
    COL_NAME(fc.parent_object_id, fc.parent_column_id) AS from_column,
    OBJECT_NAME(fk.referenced_object_id) AS to_table,
    COL_NAME(fc.referenced_object_id, fc.referenced_column_id) AS to_column
FROM sys.foreign_keys AS fk
INNER JOIN sys.foreign_key_columns AS fc 
    ON fk.object_id = fc.constraint_object_id
WHERE fk.parent_object_id = OBJECT_ID('audit_logs');

PRINT '';
PRINT '=== Check Complete ===';
