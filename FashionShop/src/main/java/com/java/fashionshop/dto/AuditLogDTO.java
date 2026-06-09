package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO cho AuditLog
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogDTO {
    private Long auditId;
    private Integer userId;
    private String userFullName;
    private String action;
    private String tableName;
    private Integer recordId;
    private String oldData;
    private String newData;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}
