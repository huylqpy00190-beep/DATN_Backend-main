package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for OrderAddressEntity
 * Address snapshot at order time
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAddressDTO {
    private Integer orderAddressId;
    private Integer orderId;
    private String customerName;
    private String phoneNumber;
    private String addressLine;
    private Integer provinceId;
    private String provinceName;
    private Integer districtId;
    private String districtName;
    private Integer wardId;
    private String wardName;
    private LocalDateTime createdAt;
    
    // Computed field
    private String fullAddress;
}
