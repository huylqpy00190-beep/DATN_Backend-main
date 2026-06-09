package com.java.fashionshop.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSalePurchaseResponse {
    private Boolean success;
    private String message;
    private Integer orderId;
    private Integer flashSaleOrderId;
    private Integer flashSaleProductId;
    private Integer productVariantId;
    private Integer quantity;
    private BigDecimal flashSalePrice;
    private BigDecimal totalAmount;
    private String paymentUrl; // For VNPay
}
