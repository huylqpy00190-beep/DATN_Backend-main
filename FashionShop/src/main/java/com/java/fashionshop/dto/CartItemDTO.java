package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for CartItemEntity
 * Replaces CartDetailDTO
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDTO {
    private Integer cartItemId;
    private Integer cartId;
    private Integer productVariantId;
    private Integer quantity;
    private LocalDateTime addedAt;
    private LocalDateTime updatedAt;
    
    // Product information
    private Integer productId;
    private String productName;
    private String colorName;
    private String sizeName;
    private BigDecimal price;
    private String imageUrl;
    private Integer stock;
    
    // Computed fields
    private BigDecimal subtotal;
    private Boolean isAvailable;
}
