package com.java.fashionshop.entity;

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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Product Entity - Maps to 'products' table in 3NF database
 * Represents base product information without variants
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "IX_Products_Category", columnList = "category_id, status"),
    @Index(name = "IX_Products_Brand", columnList = "brand_id, status")
})
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class ProductEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    @Column(name = "product_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String productName;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @NotNull(message = "Category is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnore
    private CategoryEntity category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    @JsonIgnore
    private BrandEntity brand;

    @Min(value = 0, message = "View count must not be negative")
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    @NotNull(message = "Status is required")
    @Column(nullable = false)
    private Boolean status = true;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull(message = "Updated date is required")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Relationships
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ProductVariantEntity> variants;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<ProductImageEntity> images;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<WishlistEntity> wishlists;
    
    @OneToMany(mappedBy = "product")
    @JsonIgnore
    private List<ProductViewEntity> productViews;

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

    public void incrementViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }

    public boolean hasVariants() {
        return variants != null && !variants.isEmpty();
    }
    
    // DEPRECATED: For backward compatibility with old code
    @Deprecated
    public String getName() {
        return this.productName;
    }
    
    @Deprecated
    public void setName(String name) {
        this.productName = name;
    }
    
    @Deprecated
    public LocalDateTime getDateCreated() {
        return this.createdAt;
    }
    
    @Deprecated
    public void setDateCreated(LocalDateTime dateCreated) {
        this.createdAt = dateCreated;
    }
}
