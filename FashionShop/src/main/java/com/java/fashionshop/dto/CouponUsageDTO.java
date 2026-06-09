package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for CouponUsageEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponUsageDTO {
    private Integer usageId;
    private Integer couponId;
    private String couponCode;
    private Integer userId;
    private String userName;
    private Integer orderId;
    private String orderNumber;
    private BigDecimal discountAmount;
    private LocalDateTime usedAt;
}
