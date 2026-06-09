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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * FlashSaleUserLimit Entity - Maps to 'flash_sale_user_limits' table in 3NF database
 * Tracks per-user purchase limits for flash sale products
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "flash_sale_user_limits")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleUserLimitEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "limit_id")
    private Integer limitId;

    @NotNull(message = "Flash sale is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_id", nullable = false)
    @JsonIgnore
    private FlashSaleEntity flashSale;

    @NotNull(message = "Flash sale product is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_product_id", nullable = false)
    @JsonIgnore
    private FlashSaleProductEntity flashSaleProduct;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    @NotNull(message = "Purchased quantity is required")
    @Min(value = 0, message = "Purchased quantity must not be negative")
    @Column(name = "purchased_quantity", nullable = false)
    private Integer purchasedQuantity = 0;

    @Column(name = "last_purchase_at")
    private LocalDateTime lastPurchaseAt;

    @PreUpdate
    protected void onUpdate() {
        lastPurchaseAt = LocalDateTime.now();
    }

    // Helper methods
    public boolean canPurchaseMore(int requestedQuantity, int maxPerUser) {
        return (purchasedQuantity + requestedQuantity) <= maxPerUser;
    }

    public void recordPurchase(int quantity) {
        this.purchasedQuantity += quantity;
        this.lastPurchaseAt = LocalDateTime.now();
    }
}
