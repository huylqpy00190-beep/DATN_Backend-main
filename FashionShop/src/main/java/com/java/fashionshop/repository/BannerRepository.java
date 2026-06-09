package com.java.fashionshop.repository;

import com.java.fashionshop.entity.BannerEntity;
import com.java.fashionshop.enums.BannerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for BannerEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface BannerRepository extends JpaRepository<BannerEntity, Integer> {
    
    /**
     * Tìm banner active theo type
     */
    @Query("SELECT b FROM BannerEntity b WHERE b.bannerType = :type AND b.isActive = true AND b.startDate <= :now AND b.endDate >= :now ORDER BY b.displayOrder ASC")
    List<BannerEntity> findActiveBannersByType(BannerType type, LocalDateTime now);
    
    /**
     * Tìm tất cả banner active
     */
    @Query("SELECT b FROM BannerEntity b WHERE b.isActive = true AND b.startDate <= :now AND b.endDate >= :now ORDER BY b.displayOrder ASC")
    List<BannerEntity> findAllActiveBanners(LocalDateTime now);
    
    /**
     * Tìm banner theo type
     */
    List<BannerEntity> findByBannerTypeOrderByDisplayOrderAsc(BannerType type);
}
