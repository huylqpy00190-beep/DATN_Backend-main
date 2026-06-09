package com.java.fashionshop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.java.fashionshop.enums.FlashSaleStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleProductDTO {
    private Integer flashSaleProductId;
    private Integer flashSaleId;
    private String flashSaleName;
    private FlashSaleStatus flashSaleStatus;
    private Integer productVariantId;
    private Integer productId;
    private String productName;
    private String productImage;
    private Integer colorId;
    private String colorName;
    private Integer sizeId;
    private String sizeName;
    private BigDecimal originalPrice;
    private BigDecimal flashSalePrice;
    private BigDecimal discountPercent;
    private Integer totalQuantity;
    private Integer remainingQuantity;
    private Integer soldQuantity;
    private Integer maxQuantityPerUser;
    private Integer displayOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Computed fields
    private Integer soldPercentage;
    private Boolean isSoldOut;
    private Boolean isAvailable;
    private Integer userPurchasedQuantity; // For current user
    private Integer userCanPurchaseMore; // For current user
}
