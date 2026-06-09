package com.java.fashionshop.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FlashSaleProduct Entity - Maps to 'flash_sale_products' table in 3NF database
 * Product variants participating in flash sales with stock management
 * 
 * Features:
 * - @Version for optimistic locking to prevent oversell
 * - Race condition protection on remaining_quantity
 * - Automatic discount calculation
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance with optimistic locking
 */
@Entity
@Table(name = "flash_sale_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleProductEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flash_sale_product_id")
    private Integer flashSaleProductId;
    
    @NotNull(message = "Flash sale is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_id", nullable = false)
    @JsonIgnore
    private FlashSaleEntity flashSale;
    
    @NotNull(message = "Product variant is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id", nullable = false)
    @JsonIgnore
    private ProductVariantEntity productVariant;
    
    @NotNull(message = "Original price is required")
    @DecimalMin(value = "0.0", message = "Original price must not be negative")
    @Column(name = "original_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal originalPrice;
    
    @NotNull(message = "Flash sale price is required")
    @DecimalMin(value = "0.0", message = "Flash sale price must not be negative")
    @Column(name = "flash_sale_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal flashSalePrice;
    
    @NotNull(message = "Discount percent is required")
    @DecimalMin(value = "0.0", message = "Discount percent must not be negative")
    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;
    
    @NotNull(message = "Total quantity is required")
    @Min(value = 0, message = "Total quantity must not be negative")
    @Column(name = "total_quantity", nullable = false)
    private Integer totalQuantity;
    
    @NotNull(message = "Remaining quantity is required")
    @Min(value = 0, message = "Remaining quantity must not be negative")
    @Column(name = "remaining_quantity", nullable = false)
    private Integer remainingQuantity;
    
    @NotNull(message = "Sold quantity is required")
    @Min(value = 0, message = "Sold quantity must not be negative")
    @Column(name = "sold_quantity", nullable = false)
    private Integer soldQuantity = 0;
    
    @NotNull(message = "Max quantity per user is required")
    @Min(value = 1, message = "Max quantity per user must be at least 1")
    @Column(name = "max_quantity_per_user", nullable = false)
    private Integer maxQuantityPerUser = 5;
    
    @NotNull(message = "Active status is required")
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @NotNull(message = "Updated date is required")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // Optimistic locking - CRITICAL for preventing oversell in flash sales
    @Version
    @Column(name = "version")
    private Long version;
    
    // Relationships
    @OneToMany(mappedBy = "flashSaleProduct", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<FlashSaleOrderEntity> orders;
    
    @OneToMany(mappedBy = "flashSaleProduct", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<FlashSaleUserLimitEntity> userLimits;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateDiscountPercent();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Helper methods
    public boolean isSoldOut() {
        return remainingQuantity != null && remainingQuantity <= 0;
    }
    
    public boolean isAvailable() {
        return isActive != null && isActive && 
               !isSoldOut() && 
               flashSale != null && 
               flashSale.isActive();
    }
    
    public int getSoldPercentage() {
        if (totalQuantity == null || totalQuantity == 0) return 0;
        return (int) ((soldQuantity * 100.0) / totalQuantity);
    }
    
    public boolean canPurchase(int quantity) {
        return isAvailable() && remainingQuantity != null && remainingQuantity >= quantity;
    }

    /**
     * Decrease remaining quantity - MUST use optimistic locking via @Version
     * Service layer should handle OptimisticLockException
     */
    public boolean decreaseStock(int quantity) {
        if (!canPurchase(quantity)) {
            return false;
        }
        this.remainingQuantity -= quantity;
        this.soldQuantity = (this.soldQuantity == null ? 0 : this.soldQuantity) + quantity;
        return true;
    }

    /**
     * Calculate discount percentage from prices
     */
    private void calculateDiscountPercent() {
        if (this.originalPrice != null && this.flashSalePrice != null && 
            this.originalPrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = this.originalPrice.subtract(this.flashSalePrice);
            this.discountPercent = discount
                .divide(this.originalPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
        }
    }
    
    public BigDecimal getSavingsAmount() {
        return originalPrice != null && flashSalePrice != null ? 
            originalPrice.subtract(flashSalePrice) : BigDecimal.ZERO;
    }
}
