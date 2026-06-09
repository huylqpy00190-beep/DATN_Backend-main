package com.java.fashionshop.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFlashSaleProductRequest {
    
    @NotNull(message = "Product variant ID không được để trống")
    private Integer productVariantId;
    
    @NotNull(message = "Giá gốc không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal originalPrice;
    
    @NotNull(message = "Giá flash sale không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
    private BigDecimal flashSalePrice;
    
    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer totalQuantity;
    
    @Min(value = 1, message = "Giới hạn mua phải lớn hơn 0")
    private Integer maxQuantityPerUser = 5;
    
    private Integer displayOrder = 0;
}
