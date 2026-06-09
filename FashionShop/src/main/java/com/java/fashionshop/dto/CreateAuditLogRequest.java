package com.java.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để tạo Audit Log
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAuditLogRequest {
    
    @NotNull(message = "User ID không được để trống")
    private Integer userId;
    
    @NotBlank(message = "Action không được để trống")
    private String action; // CREATE, UPDATE, DELETE, LOGIN, LOGOUT
    
    @NotBlank(message = "Table name không được để trống")
    private String tableName;
    
    @NotNull(message = "Record ID không được để trống")
    private Integer recordId;
    
    private String oldData; // JSON
    private String newData; // JSON
    private String ipAddress;
    private String userAgent;
}
