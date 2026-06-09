package com.java.fashionshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity cho bảng inventory_logs
 * Theo dõi lịch sử nhập xuất tồn kho
 * Maps to: inventory_logs table in FashionShop_3NF database
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Entity
@Table(name = "inventory_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLogEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_variant_id", nullable = false)
    private ProductVariantEntity productVariant;
    
    @Column(name = "stock_before", nullable = false)
    private Integer stockBefore;
    
    @Column(name = "stock_change", nullable = false)
    private Integer stockChange; // Số lượng thay đổi (+ hoặc -)
    
    @Column(name = "stock_after", nullable = false)
    private Integer stockAfter;
    
    @Column(name = "reason", nullable = false, length = 100)
    private String reason; // IMPORT, ORDER, CANCEL_ORDER, RETURN_ORDER, MANUAL_ADJUST, FLASH_SALE, DAMAGED, LOST
    
    @Column(name = "reference_type", length = 50)
    private String referenceType; // ORDER, FLASH_SALE_ORDER, MANUAL
    
    @Column(name = "reference_id")
    private Integer referenceId; // order_id hoặc flash_sale_order_id
    
    @Column(name = "note", length = 500)
    private String note;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserEntity createdBy; // user_id của người thực hiện
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
