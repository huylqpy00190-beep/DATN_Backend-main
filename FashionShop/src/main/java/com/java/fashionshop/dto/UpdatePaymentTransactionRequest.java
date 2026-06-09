package com.java.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để cập nhật Payment Transaction
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePaymentTransactionRequest {
    
    @NotBlank(message = "Status không được để trống")
    private String status; // PENDING, SUCCESS, FAILED, REFUNDED
    
    private String responseData; // JSON
    private String errorMessage;
}
