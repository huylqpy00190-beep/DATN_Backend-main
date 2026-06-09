package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for ShippingTrackingEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShippingTrackingDTO {
    private Integer trackingId;
    private Integer orderId;
    private String orderNumber;
    private Integer shippingMethodId;
    private String shippingMethodName;
    private String trackingNumber;
    private String currentStatus;
    private LocalDateTime createdAt;
}
