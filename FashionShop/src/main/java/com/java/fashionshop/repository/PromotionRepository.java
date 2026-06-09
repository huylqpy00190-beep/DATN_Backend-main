package com.java.fashionshop.repository;

import com.java.fashionshop.entity.PromotionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for PromotionEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface PromotionRepository extends JpaRepository<PromotionEntity, Integer> {
    
    /**
     * Tìm promotion theo code
     */
    Optional<PromotionEntity> findByPromotionCode(String promotionCode);
    
    /**
     * Tìm tất cả promotion active
     */
    @Query("SELECT p FROM PromotionEntity p WHERE p.isActive = true AND p.startDate <= :now AND p.endDate >= :now")
    List<PromotionEntity> findAllActivePromotions(LocalDateTime now);
    
    /**
     * Tìm promotion đang diễn ra
     */
    @Query("SELECT p FROM PromotionEntity p WHERE p.isActive = true AND p.startDate <= CURRENT_TIMESTAMP AND p.endDate >= CURRENT_TIMESTAMP")
    List<PromotionEntity> findCurrentPromotions();
    
    /**
     * Tìm promotion sắp diễn ra
     */
    @Query("SELECT p FROM PromotionEntity p WHERE p.isActive = true AND p.startDate > CURRENT_TIMESTAMP ORDER BY p.startDate ASC")
    List<PromotionEntity> findUpcomingPromotions();
    
    /**
     * Kiểm tra promotion code đã tồn tại
     */
    boolean existsByPromotionCode(String promotionCode);
}
