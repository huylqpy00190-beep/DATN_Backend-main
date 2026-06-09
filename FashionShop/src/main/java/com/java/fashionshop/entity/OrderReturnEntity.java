package com.java.fashionshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.java.fashionshop.enums.OrderReturnStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * OrderReturn Entity - Maps to 'order_returns' table in 3NF database
 * Handles product return requests with full tracking
 * 
 * @author FashionShop Team
 * @version 2.0 - Refactored for 3NF compliance
 */
@Entity
@Table(name = "order_returns", indexes = {
    @Index(name = "IX_OrderReturns_Order", columnList = "order_id"),
    @Index(name = "UQ_OrderReturns_Number", columnList = "return_number", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderReturnEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_id")
    private Integer returnId;

    @NotNull(message = "Order is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore
    private OrderEntity order;

    @NotNull(message = "User is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    @NotBlank(message = "Return number is required")
    @Size(max = 50, message = "Return number must not exceed 50 characters")
    @Column(name = "return_number", nullable = false, unique = true, length = 50)
    private String returnNumber;

    @NotBlank(message = "Reason is required")
    @Size(max = 100, message = "Reason must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String reason;

    @Size(max = 500, message = "Reason detail must not exceed 500 characters")
    @Column(name = "reason_detail", columnDefinition = "NVARCHAR(500)")
    private String reasonDetail;

    @NotNull(message = "Refund amount is required")
    @DecimalMin(value = "0.0", message = "Refund amount must not be negative")
    @Column(name = "refund_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal refundAmount;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderReturnStatus status = OrderReturnStatus.PENDING;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Relationships
    @OneToMany(mappedBy = "returnRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OrderReturnMediaEntity> media;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Helper methods
    public boolean isPending() {
        return status == OrderReturnStatus.PENDING;
    }

    public boolean isApproved() {
        return status == OrderReturnStatus.APPROVED;
    }

    public boolean isCompleted() {
        return status == OrderReturnStatus.COMPLETED;
    }
}
