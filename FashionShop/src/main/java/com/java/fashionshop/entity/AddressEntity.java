package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.java.fashionshop.enums.AddressType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Address Entity - Maps to 'addresses' table in 3NF database
 * Stores user delivery addresses with Vietnamese administrative divisions
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "addresses", indexes = {
    @Index(name = "IX_Addresses_User", columnList = "user_id, is_default")
})
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class AddressEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")
    private Integer addressId;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;
    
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

    @NotNull(message = "Default status is required")
    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @NotNull(message = "Address type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "address_type", nullable = false, length = 20)
    private AddressType addressType = AddressType.HOME;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull(message = "Updated date is required")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public String getFullAddress() {
        return String.format("%s, %s, %s, %s", 
            addressLine, wardName, districtName, provinceName);
    }

    public boolean isDefault() {
        return isDefault != null && isDefault;
    }
}

