package com.java.fashionshop.repository;

import com.java.fashionshop.entity.ProductImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ProductImageEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface ProductImageRepository extends JpaRepository<ProductImageEntity, Integer> {
    
    /**
     * Tìm tất cả ảnh của product
     */
    List<ProductImageEntity> findByProduct_ProductIdOrderByDisplayOrderAsc(Integer productId);
    
    /**
     * Tìm ảnh primary của product
     */
    Optional<ProductImageEntity> findByProduct_ProductIdAndIsPrimaryTrue(Integer productId);
    
    /**
     * Xóa tất cả ảnh của product
     */
    void deleteByProduct_ProductId(Integer productId);
    
    /**
     * Đếm số ảnh của product
     */
    long countByProduct_ProductId(Integer productId);
    
    /**
     * Kiểm tra product có ảnh primary chưa
     */
    boolean existsByProduct_ProductIdAndIsPrimaryTrue(Integer productId);
}
