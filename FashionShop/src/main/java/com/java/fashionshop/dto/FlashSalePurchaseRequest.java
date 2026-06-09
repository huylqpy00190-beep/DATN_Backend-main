package com.java.fashionshop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSalePurchaseRequest {
    
    @NotNull(message = "Flash sale product ID không được để trống")
    private Integer flashSaleProductId;
    
    @NotNull(message = "Số lượng không được để trống")
    @Min(value = 1, message = "Số lượng phải lớn hơn 0")
    private Integer quantity;
    
    private Integer addressId;
    private String paymentMethod;
    private String discountCode;
    private String note;
}
