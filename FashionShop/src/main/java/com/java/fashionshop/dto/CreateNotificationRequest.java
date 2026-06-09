package com.java.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để tạo Notification
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNotificationRequest {
    
    @NotNull(message = "User ID không được để trống")
    private Integer userId;
    
    @NotBlank(message = "Type không được để trống")
    private String type; // ORDER, FLASH_SALE, VOUCHER, SYSTEM, PROMOTION, REVIEW
    
    @NotBlank(message = "Title không được để trống")
    private String title;
    
    @NotBlank(message = "Content không được để trống")
    private String content;
    
    private String referenceType; // ORDER, FLASH_SALE, DISCOUNT
    private Integer referenceId;
}
