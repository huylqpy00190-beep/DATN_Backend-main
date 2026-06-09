package com.java.fashionshop.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductVariantDTO {
    private Integer productVariantId;
    private Integer stock;
    private BigDecimal price;
    private String imageName; // Giữ lại để backward compatible
    private Integer colorId;
    private String colorName;
    private Integer sizeId;
    private String sizeName;
    
    // 🆕 Danh sách ảnh của variant (tối đa 3 ảnh)
    private List<String> imageUrls;
}
