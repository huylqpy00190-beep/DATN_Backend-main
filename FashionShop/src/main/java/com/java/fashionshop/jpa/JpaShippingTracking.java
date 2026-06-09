package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.ShippingTrackingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * JPA Repository for ShippingTrackingEntity
 * Maps to shipping_tracking table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaShippingTracking extends JpaRepository<ShippingTrackingEntity, Integer> {
    
    /**
     * Tìm tracking theo order
     */
    Optional<ShippingTrackingEntity> findByOrder_OrderId(Integer orderId);
    
    /**
     * Tìm theo tracking number
     */
    Optional<ShippingTrackingEntity> findByTrackingNumber(String trackingNumber);
    
    /**
     * Kiểm tra order đã có tracking chưa
     */
    boolean existsByOrder_OrderId(Integer orderId);
}
