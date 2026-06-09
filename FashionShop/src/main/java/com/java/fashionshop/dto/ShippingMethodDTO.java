package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for ShippingMethodEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingMethodDTO {
    private Integer shippingMethodId;
    private String methodName;
    private BigDecimal baseFee;
    private Integer estimatedDays;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
