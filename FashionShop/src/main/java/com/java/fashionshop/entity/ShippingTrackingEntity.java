package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.java.fashionshop.enums.ShippingStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ShippingTracking Entity - Maps to 'shipping_tracking' table in 3NF database
 * Tracks shipment status and delivery information
 * 
 * @author FashionShop Team
 * @version 2.0 - New entity for 3NF compliance
 */
@Entity
@Table(name = "shipping_tracking",
    uniqueConstraints = {
        @UniqueConstraint(name = "UQ_ShippingTracking_Order", columnNames = {"order_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingTrackingEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_id")
    private Integer trackingId;

    @NotNull(message = "Order is required")
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    @JsonIgnore
    private OrderEntity order;

    @NotNull(message = "Shipping method is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipping_method_id", nullable = false)
    @JsonIgnore
    private ShippingMethodEntity shippingMethod;

    @Size(max = 100, message = "Tracking number must not exceed 100 characters")
    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "current_status", nullable = false, length = 50)
    private ShippingStatus currentStatus = ShippingStatus.PENDING;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public boolean isDelivered() {
        return currentStatus == ShippingStatus.DELIVERED;
    }

    public boolean isInTransit() {
        return currentStatus == ShippingStatus.IN_TRANSIT || 
               currentStatus == ShippingStatus.OUT_FOR_DELIVERY;
    }
}
