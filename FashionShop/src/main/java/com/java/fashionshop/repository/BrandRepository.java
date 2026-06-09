package com.java.fashionshop.repository;

import com.java.fashionshop.entity.BrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for BrandEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface BrandRepository extends JpaRepository<BrandEntity, Integer> {
    
    /**
     * Tìm brand theo tên
     */
    Optional<BrandEntity> findByBrandName(String brandName);
    
    /**
     * Tìm tất cả brand active
     */
    List<BrandEntity> findByStatusTrue();
    
    /**
     * Kiểm tra brand đã tồn tại theo tên
     */
    boolean existsByBrandName(String brandName);
    
    /**
     * Đếm số lượng product theo brand
     */
    @Query("SELECT COUNT(p) FROM ProductEntity p WHERE p.brand.brandId = :brandId")
    long countProductsByBrandId(Integer brandId);
}
