package com.java.fashionshop.entity;

import java.math.BigDecimal;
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
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ProductVariant Entity - Maps to 'product_variants' table in 3NF database
 * Represents specific product variations (color + size combinations)
 * 
 * Features:
 * - Optimistic locking with @Version to prevent race conditions
 * - Unique constraint on (product_id, color_id, size_id)
 * - Validation for price and stock
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance with optimistic locking
 */
@Entity
@Table(name = "product_variants", 
    indexes = {
        @Index(name = "IX_ProductVariants_Product", columnList = "product_id, status")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_ProductVariants_Combination", 
            columnNames = {"product_id", "color_id", "size_id"})
    }
)
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class ProductVariantEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_variant_id")
    private Integer productVariantId;

    @NotNull(message = "Product is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private ProductEntity product;

    @NotNull(message = "Color is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "color_id", nullable = false)
    @JsonIgnore
    private ColorEntity color;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "size_id")
    @JsonIgnore
    private SizeEntity size;

    @Size(max = 100, message = "SKU must not exceed 100 characters")
    @Column(length = 100)
    private String sku;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must not be negative")
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock must not be negative")
    @Column(nullable = false)
    private Integer stock = 0;

    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @NotNull(message = "Status is required")
    @Column(nullable = false)
    private Boolean status = true;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull(message = "Updated date is required")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Optimistic locking to prevent race conditions on stock updates
    @Version
    @Column(name = "version")
    private Long version;

    // Relationships
    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<CartItemEntity> cartItems;

    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OrderItemEntity> orderItems;
    
    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<PromotionProductEntity> promotionProducts;

    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<FlashSaleProductEntity> flashSaleProducts;

    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<InventoryLogEntity> inventoryLogs;
    
    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<VariantImageEntity> variantImages;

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
    public boolean isActive() {
        return status != null && status;
    }

    public boolean isInStock() {
        return stock != null && stock > 0;
    }

    public boolean hasStock(int quantity) {
        return stock != null && stock >= quantity;
    }

    /**
     * Decrease stock - use this method to ensure proper tracking
     * @param quantity Amount to decrease
     * @return true if successful, false if insufficient stock
     */
    public boolean decreaseStock(int quantity) {
        if (!hasStock(quantity)) {
            return false;
        }
        this.stock -= quantity;
        return true;
    }

    /**
     * Increase stock - use this method for restocking
     * @param quantity Amount to increase
     */
    public void increaseStock(int quantity) {
        this.stock = (this.stock == null ? 0 : this.stock) + quantity;
    }

    public String getVariantName() {
        StringBuilder name = new StringBuilder();
        if (product != null && product.getProductName() != null) {
            name.append(product.getProductName());
        }
        if (color != null && color.getColorName() != null) {
            name.append(" - ").append(color.getColorName());
        }
        if (size != null && size.getSizeName() != null) {
            name.append(" - ").append(size.getSizeName());
        }
        return name.toString();
    }
    
    // DEPRECATED: For backward compatibility with old code
    @Deprecated
    public String getImageName() {
        return this.imageUrl;
    }
    
    @Deprecated
    public void setImageName(String imageName) {
        this.imageUrl = imageName;
    }
}
