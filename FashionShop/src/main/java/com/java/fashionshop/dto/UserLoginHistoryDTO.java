package com.java.fashionshop.dto;

import com.java.fashionshop.enums.LoginStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for UserLoginHistoryEntity
 * Login audit trail
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginHistoryDTO {
    private Long loginId;
    private Integer userId;
    private String userName;
    private LoginStatus loginStatus;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
    
    // Computed fields
    private String deviceInfo;
    private String browserInfo;
    private String location;
}
