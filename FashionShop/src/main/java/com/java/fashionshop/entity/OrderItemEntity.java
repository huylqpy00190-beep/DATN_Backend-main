package com.java.fashionshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OrderItem Entity - Maps to 'order_items' table in 3NF database
 * Represents individual items within an order with snapshot of product details
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "IX_OrderItems_Order", columnList = "order_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Integer orderItemId;

    @NotNull(message = "Order is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore
    private OrderEntity order;

    @NotNull(message = "Product variant is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id", nullable = false)
    @JsonIgnore
    private ProductVariantEntity productVariant;

    // Snapshot of product details at time of purchase
    @NotBlank(message = "Product name is required")
    @Size(max = 255, message = "Product name must not exceed 255 characters")
    @Column(name = "product_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String productName;

    @NotBlank(message = "Color name is required")
    @Size(max = 50, message = "Color name must not exceed 50 characters")
    @Column(name = "color_name", nullable = false, columnDefinition = "NVARCHAR(50)")
    private String colorName;

    @Size(max = 20, message = "Size name must not exceed 20 characters")
    @Column(name = "size_name", columnDefinition = "NVARCHAR(20)")
    private String sizeName;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price must not be negative")
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "Subtotal is required")
    @DecimalMin(value = "0.0", message = "Subtotal must not be negative")
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal subtotal;

    @NotNull(message = "Discount amount is required")
    @DecimalMin(value = "0.0", message = "Discount amount must not be negative")
    @Column(name = "discount_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull(message = "Final amount is required")
    @DecimalMin(value = "0.0", message = "Final amount must not be negative")
    @Column(name = "final_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal finalAmount;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relationships
    @OneToOne(mappedBy = "orderItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private ReviewEntity review;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        calculateAmounts();
    }

    // Helper methods
    public void calculateAmounts() {
        this.subtotal = this.price.multiply(BigDecimal.valueOf(this.quantity));
        this.finalAmount = this.subtotal.subtract(
            this.discountAmount != null ? this.discountAmount : BigDecimal.ZERO
        );
    }

    public boolean canBeReviewed() {
        return review == null && order != null && order.isDelivered();
    }
    
    // DEPRECATED: For backward compatibility with old code
    @Deprecated
    public Integer getOrderDetailId() {
        return this.orderItemId;
    }
    
    @Deprecated
    public void setOrderDetailId(Integer orderDetailId) {
        this.orderItemId = orderDetailId;
    }
    
    @Deprecated
    public OrderEntity getOrder() {
        return this.order;
    }
}
