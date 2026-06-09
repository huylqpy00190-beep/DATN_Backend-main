package com.java.fashionshop.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cart Entity - Maps to 'carts' table in 3NF database
 * Represents a user's shopping cart (one cart per user)
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "carts",
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_Carts_User", columnNames = {"user_id"})
    }
)
@Data 
@NoArgsConstructor 
@AllArgsConstructor
public class CartEntity {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Integer cartId;

    @NotNull(message = "User is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private UserEntity user;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @NotNull(message = "Updated date is required")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Relationships - CRITICAL: This field is needed by CartService
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<CartItemEntity> cartItems = new ArrayList<>();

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
    public int getTotalItems() {
        return cartItems != null ? cartItems.size() : 0;
    }

    public int getTotalQuantity() {
        return cartItems != null ? cartItems.stream()
            .mapToInt(CartItemEntity::getQuantity)
            .sum() : 0;
    }
    
    // DEPRECATED: For backward compatibility with old code using 'details'
    @Deprecated
    public List<CartItemEntity> getDetails() {
        return cartItems;
    }
    
    @Deprecated
    public void setDetails(List<CartItemEntity> items) {
        this.cartItems = items;
    }
    
    @Deprecated
    public List<CartItemEntity> getItems() {
        return cartItems;
    }
    
    @Deprecated
    public void setItems(List<CartItemEntity> items) {
        this.cartItems = items;
    }
}
