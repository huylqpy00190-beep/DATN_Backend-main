package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.ShippingMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for ShippingMethodEntity
 * Maps to shipping_methods table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaShippingMethod extends JpaRepository<ShippingMethodEntity, Integer> {
    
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
