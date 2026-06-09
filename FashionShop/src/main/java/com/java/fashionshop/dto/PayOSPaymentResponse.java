package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * PayOS Payment Response DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayOSPaymentResponse {
    private String checkoutUrl;
    private String paymentLinkId;
    private String orderCode;
    private String qrCode;
}
