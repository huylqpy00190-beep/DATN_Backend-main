package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
 * Color Entity - Maps to 'colors' table in 3NF database
 * Represents product color attributes
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "colors")
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class ColorEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "color_id")
    private Integer colorId;
    
    @NotBlank(message = "Color name is required")
    @Size(max = 50, message = "Color name must not exceed 50 characters")
    @Column(name = "color_name", nullable = false, unique = true, columnDefinition = "NVARCHAR(50)")
    private String colorName;

    @Size(max = 20, message = "Color code must not exceed 20 characters")
    @Column(name = "color_code", length = 20)
    private String colorCode;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
