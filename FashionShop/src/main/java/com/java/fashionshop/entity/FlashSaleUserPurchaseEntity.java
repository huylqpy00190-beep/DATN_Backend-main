package com.java.fashionshop.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "flash_sale_user_purchase")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleUserPurchaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flash_sale_user_purchase_id")
    private Integer flashSaleUserPurchaseId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_id", nullable = false)
    private FlashSaleEntity flashSale;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flash_sale_product_id", nullable = false)
    private FlashSaleProductEntity flashSaleProduct;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @Column(name = "purchased_quantity", nullable = false)
    private Integer purchasedQuantity = 0;
    
    @Column(name = "last_purchase_at")
    private LocalDateTime lastPurchaseAt;
    
    public boolean canPurchaseMore(int quantity, int maxPerUser) {
        return (purchasedQuantity + quantity) <= maxPerUser;
    }
}
