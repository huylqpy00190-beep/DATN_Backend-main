package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.BrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for BrandEntity
 * Maps to brands table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaBrand extends JpaRepository<BrandEntity, Integer> {
    
    /**
     * Tìm brand theo tên
     */
    Optional<BrandEntity> findByBrandName(String brandName);
    
    /**
     * Tìm tất cả brand active
     */
    List<BrandEntity> findByStatusTrueOrderByBrandNameAsc();
    
    /**
     * Kiểm tra brand đã tồn tại
     */
    boolean existsByBrandName(String brandName);
    
    /**
     * Đếm số product của brand
     */
    @Query("SELECT COUNT(p) FROM ProductEntity p WHERE p.brand.brandId = :brandId")
    long countProductsByBrandId(Integer brandId);
}
