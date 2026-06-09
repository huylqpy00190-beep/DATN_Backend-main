-- Script to fix audit_logs.changed_by column type mismatch
-- Run this BEFORE starting the application

USE FashionShopDB1;
GO

PRINT '=== Starting Migration ===';
PRINT '';

-- Step 1: Check current data types
PRINT 'Current data types:';
SELECT 
    'audit_logs.changed_by' AS column_name, 
    DATA_TYPE, 
    CHARACTER_MAXIMUM_LENGTH,
    NUMERIC_PRECISION,
    NUMERIC_SCALE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'audit_logs' AND COLUMN_NAME = 'changed_by';

SELECT 
    'users.user_id' AS column_name, 
    DATA_TYPE, 
    CHARACTER_MAXIMUM_LENGTH,
    NUMERIC_PRECISION,
    NUMERIC_SCALE
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'users' AND COLUMN_NAME = 'user_id';
GO

-- Step 2: Drop ALL foreign key constraints on audit_logs.changed_by
DECLARE @sql NVARCHAR(MAX) = '';

SELECT @sql = @sql + 'ALTER TABLE ' + QUOTENAME(SCHEMA_NAME(t.schema_id)) + '.' + QUOTENAME(t.name) 
    + ' DROP CONSTRAINT ' + QUOTENAME(fk.name) + ';' + CHAR(13)
FROM sys.foreign_keys fk
INNER JOIN sys.tables t ON fk.parent_object_id = t.object_id
INNER JOIN sys.foreign_key_columns fkc ON fk.object_id = fkc.constraint_object_id
WHERE fkc.parent_object_id = OBJECT_ID('audit_logs')
  AND COL_NAME(fkc.parent_object_id, fkc.parent_column_id) = 'changed_by';

IF @sql <> ''
BEGIN
    PRINT 'Dropping foreign key constraints:';
    PRINT @sql;
    EXEC sp_executesql @sql;
    PRINT 'Foreign key constraints dropped successfully';
END
ELSE
BEGIN
    PRINT 'No foreign key constraints found on audit_logs.changed_by';
END
GO

-- Step 3: Alter the column type
PRINT '';
PRINT 'Changing column type from bigint/numeric to int...';

-- Check if there are any non-NULL values that would be out of range for INT
DECLARE @maxValue BIGINT;
DECLARE @minValue BIGINT;

SELECT @maxValue = MAX(CAST(changed_by AS BIGINT)), 
       @minValue = MIN(CAST(changed_by AS BIGINT))
FROM audit_logs 
WHERE changed_by IS NOT NULL;

IF @maxValue > 2147483647 OR @minValue < -2147483648
BEGIN
    PRINT 'WARNING: Some values in changed_by are out of range for INT type!';
    PRINT 'Max value: ' + CAST(@maxValue AS VARCHAR(20));
    PRINT 'Min value: ' + CAST(@minValue AS VARCHAR(20));
    PRINT 'Please clean up data before migration.';
END
ELSE
BEGIN
    -- Safe to convert
    ALTER TABLE audit_logs ALTER COLUMN changed_by INT NULL;
    PRINT 'Column changed_by type changed to INT successfully';
END
GO

-- Step 4: Recreate the foreign key constraint
PRINT '';
PRINT 'Recreating foreign key constraint...';

ALTER TABLE audit_logs 
ADD CONSTRAINT FK7lp4ppuidyl34g5lxxq1dskiy 
FOREIGN KEY (changed_by) REFERENCES users(user_id);
GO

PRINT 'Foreign key constraint recreated successfully';
PRINT '';
PRINT '=== Migration completed! ===';
PRINT '';

-- Step 5: Verify the changes
PRINT 'Verification:';
SELECT 
    'audit_logs.changed_by' AS column_name, 
    DATA_TYPE, 
    NUMERIC_PRECISION
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_NAME = 'audit_logs' AND COLUMN_NAME = 'changed_by';

SELECT 
    fk.name AS constraint_name,
    OBJECT_NAME(fk.parent_object_id) AS table_name,
    COL_NAME(fc.parent_object_id, fc.parent_column_id) AS column_name,
    OBJECT_NAME(fk.referenced_object_id) AS referenced_table,
    COL_NAME(fc.referenced_object_id, fc.referenced_column_id) AS referenced_column
FROM sys.foreign_keys AS fk
INNER JOIN sys.foreign_key_columns AS fc 
    ON fk.object_id = fc.constraint_object_id
WHERE fk.name = 'FK7lp4ppuidyl34g5lxxq1dskiy';
GO
