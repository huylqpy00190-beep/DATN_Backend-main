package com.java.fashionshop.repository;

import com.java.fashionshop.entity.ShippingMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ShippingMethodEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface ShippingMethodRepository extends JpaRepository<ShippingMethodEntity, Integer> {
    
    /**
     * Tìm shipping method theo tên
     */
    Optional<ShippingMethodEntity> findByMethodName(String methodName);
    
    /**
     * Tìm tất cả shipping method active
     */
    List<ShippingMethodEntity> findByIsActiveTrueOrderByBaseFeeAsc();
    
    /**
     * Kiểm tra shipping method đã tồn tại
     */
    boolean existsByMethodName(String methodName);
}
