package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for WishlistEntity
 * Replaces FavoriteDTO
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistDTO {
    private Integer wishlistId;
    private Integer userId;
    private Integer productId;
    private LocalDateTime addedAt;
    
    // Product information
    private String productName;
    private String description;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String primaryImageUrl;
    private Boolean isAvailable;
    private Integer viewCount;
}
