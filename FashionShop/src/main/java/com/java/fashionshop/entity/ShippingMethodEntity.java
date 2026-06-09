package com.java.fashionshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ShippingMethod Entity - Maps to 'shipping_methods' table in 3NF database
 * Defines available shipping options with pricing
 * 
 * @author FashionShop Team
 * @version 2.0 - New entity for 3NF compliance
 */
@Entity
@Table(name = "shipping_methods",
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_ShippingMethods_Name", columnNames = {"method_name"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingMethodEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shipping_method_id")
    private Integer shippingMethodId;

    @NotBlank(message = "Method name is required")
    @Size(max = 100, message = "Method name must not exceed 100 characters")
    @Column(name = "method_name", nullable = false, unique = true, columnDefinition = "NVARCHAR(100)")
    private String methodName;

    @NotNull(message = "Base fee is required")
    @DecimalMin(value = "0.0", message = "Base fee must not be negative")
    @Column(name = "base_fee", nullable = false, precision = 18, scale = 2)
    private BigDecimal baseFee = BigDecimal.ZERO;

    @NotNull(message = "Estimated days is required")
    @Min(value = 1, message = "Estimated days must be at least 1")
    @Column(name = "estimated_days", nullable = false)
    private Integer estimatedDays = 3;

    @NotNull(message = "Active status is required")
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return isActive != null && isActive;
    }
}
