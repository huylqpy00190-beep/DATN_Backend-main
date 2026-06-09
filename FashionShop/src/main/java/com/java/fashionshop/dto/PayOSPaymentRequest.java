package com.java.fashionshop.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PayOS Payment Request DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOSPaymentRequest {
    private Integer orderId;
    private BigDecimal amount;
    private String description;
    private String returnUrl;
    private String cancelUrl;
}
