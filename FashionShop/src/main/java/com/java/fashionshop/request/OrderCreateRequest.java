package com.java.fashionshop.request;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderCreateRequest {

    private String address; // Legacy field - kept for backward compatibility
    
    // Shipping address fields
    private String customerName;
    private String phoneNumber;
    private String addressLine;
    private Integer provinceId;
    private String provinceName;
    private Integer districtId;
    private String districtName;
    private Integer wardId;
    private String wardName;

    private String paymentMethod;

    private String discountCode;
    
    private BigDecimal discountAmount;
    
    private BigDecimal ShippingFee;

    private List<OrderDetailRequest> orderDetails;

    private String idempotencyKey;
    private Integer status;
 
    @Data
    public static class OrderDetailRequest {
        private Integer productVariantId;
        private Integer quantity;
        private BigDecimal price;
       
    }
}