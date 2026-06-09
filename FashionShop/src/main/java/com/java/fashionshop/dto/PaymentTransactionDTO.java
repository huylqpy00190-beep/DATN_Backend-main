package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO cho PaymentTransaction
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionDTO {
    private Long transactionId;
    private Integer orderId;
    private String transactionCode;
    private String gateway;
    private BigDecimal amount;
    private String status;
    private String requestData;
    private String responseData;
    private String errorMessage;
    private String ipAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
