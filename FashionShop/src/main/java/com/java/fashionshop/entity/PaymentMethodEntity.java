package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
 * PaymentMethod Entity - Maps to 'payment_methods' table in 3NF database
 * Defines available payment methods in the system
 * 
 * @author FashionShop Team
 * @version 2.0 - New entity for 3NF compliance
 */
@Entity
@Table(name = "payment_methods",
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_PaymentMethods_Code", columnNames = {"method_code"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_method_id")
    private Integer paymentMethodId;

    @NotBlank(message = "Method code is required")
    @Size(max = 50, message = "Method code must not exceed 50 characters")
    @Column(name = "method_code", nullable = false, unique = true, length = 50)
    private String methodCode;

    @NotBlank(message = "Method name is required")
    @Size(max = 100, message = "Method name must not exceed 100 characters")
    @Column(name = "method_name", nullable = false, columnDefinition = "NVARCHAR(100)")
    private String methodName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(columnDefinition = "NVARCHAR(500)")
    private String description;

    @NotNull(message = "Active status is required")
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @NotNull(message = "Display order is required")
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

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
