package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for OrderItemEntity
 * Replaces OrderDetailDTO with snapshot fields
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDTO {
    private Integer orderItemId;
    private Integer orderId;
    private Integer productVariantId;
    
    // Snapshot fields at order time
    private String productName;
    private String colorName;
    private String sizeName;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private LocalDateTime createdAt;
    
    // Additional info
    private Boolean canReview;
    private Boolean hasReviewed;
}
