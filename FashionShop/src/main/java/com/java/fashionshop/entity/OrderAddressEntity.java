package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OrderAddress Entity - Maps to 'order_addresses' table in 3NF database
 * Snapshot of delivery address at the time of order placement
 * This ensures address history is preserved even if user updates their address
 * 
 * @author FashionShop Team
 * @version 2.0 - New entity for 3NF compliance
 */
@Entity
@Table(name = "order_addresses",
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_OrderAddresses_Order", columnNames = {"order_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderAddressEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_address_id")
    private Integer orderAddressId;

    @NotNull(message = "Order is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonIgnore
    private OrderEntity order;

    @NotBlank(message = "Customer name is required")
    @Size(max = 100, message = "Customer name must not exceed 100 characters")
    @Column(name = "customer_name", nullable = false, columnDefinition = "NVARCHAR(100)")
    private String customerName;

    @NotBlank(message = "Phone number is required")
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @NotBlank(message = "Address line is required")
    @Size(max = 300, message = "Address must not exceed 300 characters")
    @Column(name = "address_line", nullable = false, columnDefinition = "NVARCHAR(300)")
    private String addressLine;

    @NotNull(message = "Province ID is required")
    @Column(name = "province_id", nullable = false)
    private Integer provinceId;

    @NotBlank(message = "Province name is required")
    @Size(max = 100, message = "Province name must not exceed 100 characters")
    @Column(name = "province_name", nullable = false, columnDefinition = "NVARCHAR(100)")
    private String provinceName;

    @NotNull(message = "District ID is required")
    @Column(name = "district_id", nullable = false)
    private Integer districtId;

    @NotBlank(message = "District name is required")
    @Size(max = 100, message = "District name must not exceed 100 characters")
    @Column(name = "district_name", nullable = false, columnDefinition = "NVARCHAR(100)")
    private String districtName;

    @NotNull(message = "Ward ID is required")
    @Column(name = "ward_id", nullable = false)
    private Integer wardId;

    @NotBlank(message = "Ward name is required")
    @Size(max = 100, message = "Ward name must not exceed 100 characters")
    @Column(name = "ward_name", nullable = false, columnDefinition = "NVARCHAR(100)")
    private String wardName;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Helper methods
    public String getFullAddress() {
        return String.format("%s, %s, %s, %s", 
            addressLine, wardName, districtName, provinceName);
    }

    /**
     * Create OrderAddress from existing Address
     */
    public static OrderAddressEntity fromAddress(AddressEntity address) {
        OrderAddressEntity orderAddress = new OrderAddressEntity();
        orderAddress.setCustomerName(address.getCustomerName());
        orderAddress.setPhoneNumber(address.getPhoneNumber());
        orderAddress.setAddressLine(address.getAddressLine());
        orderAddress.setProvinceId(address.getProvinceId());
        orderAddress.setProvinceName(address.getProvinceName());
        orderAddress.setDistrictId(address.getDistrictId());
        orderAddress.setDistrictName(address.getDistrictName());
        orderAddress.setWardId(address.getWardId());
        orderAddress.setWardName(address.getWardName());
        return orderAddress;
    }
}
