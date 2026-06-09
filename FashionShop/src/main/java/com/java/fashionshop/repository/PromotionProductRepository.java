package com.java.fashionshop.repository;

import com.java.fashionshop.entity.PromotionProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for PromotionProductEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface PromotionProductRepository extends JpaRepository<PromotionProductEntity, Integer> {
    
    /**
     * Tìm product variants trong promotion
     */
    List<PromotionProductEntity> findByPromotion_PromotionId(Integer promotionId);
    
    /**
     * Tìm promotion của product variant
     */
    List<PromotionProductEntity> findByProductVariant_ProductVariantId(Integer productVariantId);
    
    /**
     * Kiểm tra product variant đã có trong promotion chưa
     */
    boolean existsByPromotion_PromotionIdAndProductVariant_ProductVariantId(Integer promotionId, Integer productVariantId);
    
    /**
     * Xóa tất cả product trong promotion
     */
    void deleteByPromotion_PromotionId(Integer promotionId);
    
    /**
     * Đếm số product trong promotion
     */
    long countByPromotion_PromotionId(Integer promotionId);
    
    /**
     * Tìm active promotion của product variant
     */
    @Query("SELECT pp FROM PromotionProductEntity pp " +
           "JOIN pp.promotion p " +
           "WHERE pp.productVariant.productVariantId = :productVariantId " +
           "AND p.isActive = true " +
           "AND p.startDate <= CURRENT_TIMESTAMP " +
           "AND p.endDate >= CURRENT_TIMESTAMP")
    List<PromotionProductEntity> findActivePromotionsByProductVariant(Integer productVariantId);
}
