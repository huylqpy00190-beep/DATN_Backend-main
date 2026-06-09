package com.java.fashionshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity cho bảng audit_logs
 * Ghi lại toàn bộ thao tác quan trọng của Admin và Super Admin
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "IX_AuditLogs_ChangedBy", columnList = "changed_by, changed_at"),
    @Index(name = "IX_AuditLogs_Entity", columnList = "entity_name, entity_id, changed_at"),
    @Index(name = "IX_AuditLogs_Action", columnList = "action, changed_at"),
    @Index(name = "IX_AuditLogs_ChangedAt", columnList = "changed_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;
    
    @Column(name = "entity_name", nullable = false, length = 100)
    private String entityName; // product, order, user, etc.
    
    @Column(name = "entity_id", nullable = false)
    private Long entityId; // ID của record bị thay đổi
    
    @Column(name = "action", nullable = false, length = 20)
    private String action; // CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    
    @Column(name = "old_value", columnDefinition = "NVARCHAR(MAX)")
    private String oldValue; // JSON của dữ liệu cũ
    
    @Column(name = "new_value", columnDefinition = "NVARCHAR(MAX)")
    private String newValue; // JSON của dữ liệu mới
    
    @Column(name = "changed_by")
    private Integer changedBy; // User ID who made the change
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by", insertable = false, updatable = false)
    private UserEntity changedByUser;
    
    @Column(name = "changed_at")
    private LocalDateTime changedAt;
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(name = "user_agent", length = 255)
    private String userAgent;
    
    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }
}
