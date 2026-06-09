package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Size Entity - Maps to 'sizes' table in 3NF database
 * Represents product size attributes
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "sizes")
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class SizeEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "size_id")
    private Integer sizeId;
    
    @NotBlank(message = "Size name is required")
    @Size(max = 20, message = "Size name must not exceed 20 characters")
    @Column(name = "size_name", nullable = false, unique = true, columnDefinition = "NVARCHAR(20)")
    private String sizeName;

    @NotNull(message = "Size order is required")
    @Column(name = "size_order", nullable = false)
    private Integer sizeOrder = 0;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
