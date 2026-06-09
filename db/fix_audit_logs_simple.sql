-- Simple script to fix audit_logs table
-- WARNING: This will DELETE all data in audit_logs table!
-- Only use if you don't need the audit log history

USE FashionShopDB1;
GO

PRINT '=== WARNING: This will delete all audit_logs data ===';
PRINT 'Press Ctrl+C to cancel within 5 seconds...';
WAITFOR DELAY '00:00:05';
GO

-- Step 1: Drop all foreign keys on audit_logs
DECLARE @sql NVARCHAR(MAX) = '';

-- Drop foreign keys FROM audit_logs TO other tables
SELECT @sql = @sql + 'ALTER TABLE audit_logs DROP CONSTRAINT ' + QUOTENAME(fk.name) + ';' + CHAR(13)
FROM sys.foreign_keys fk
WHERE fk.parent_object_id = OBJECT_ID('audit_logs');

IF @sql <> ''
BEGIN
    PRINT 'Dropping foreign key constraints from audit_logs...';
    EXEC sp_executesql @sql;
END

-- Step 2: Drop the entire table
IF OBJECT_ID('audit_logs', 'U') IS NOT NULL
BEGIN
    DROP TABLE audit_logs;
    PRINT 'Table audit_logs dropped successfully';
END
GO

-- Step 3: Recreate the table with correct data types
CREATE TABLE audit_logs (
    log_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    entity_name NVARCHAR(100) NOT NULL,
    entity_id BIGINT NOT NULL,
    action NVARCHAR(20) NOT NULL,
    old_value NVARCHAR(MAX),
    new_value NVARCHAR(MAX),
    changed_by INT NULL,  -- INT to match users.user_id
    changed_at DATETIME2(6),
    ip_address NVARCHAR(45),
    user_agent NVARCHAR(255)
);
GO

-- Step 4: Create indexes
CREATE INDEX IX_AuditLogs_ChangedBy ON audit_logs(changed_by, changed_at);
CREATE INDEX IX_AuditLogs_Entity ON audit_logs(entity_name, entity_id, changed_at);
CREATE INDEX IX_AuditLogs_Action ON audit_logs(action, changed_at);
CREATE INDEX IX_AuditLogs_ChangedAt ON audit_logs(changed_at);
GO

-- Step 5: Create foreign key
ALTER TABLE audit_logs 
ADD CONSTRAINT FK7lp4ppuidyl34g5lxxq1dskiy 
FOREIGN KEY (changed_by) REFERENCES users(user_id);
GO

PRINT '';
PRINT '=== Migration completed successfully ===';
PRINT 'Table audit_logs recreated with correct data types';
