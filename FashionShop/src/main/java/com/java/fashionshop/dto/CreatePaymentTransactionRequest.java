package com.java.fashionshop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO để tạo Payment Transaction
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentTransactionRequest {
    
    @NotNull(message = "Order ID không được để trống")
    private Integer orderId;
    
    @NotBlank(message = "Transaction code không được để trống")
    private String transactionCode;
    
    @NotBlank(message = "Gateway không được để trống")
    private String gateway; // VNPAY, MOMO, COD, BANK_TRANSFER
    
    @NotNull(message = "Amount không được để trống")
    @DecimalMin(value = "0.0", message = "Amount phải >= 0")
    private BigDecimal amount;
    
    private String status; // PENDING, SUCCESS, FAILED, REFUNDED
    private String requestData; // JSON
    private String responseData; // JSON
    private String errorMessage;
    private String ipAddress;
}
