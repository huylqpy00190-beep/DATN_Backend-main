package com.java.fashionshop.repository;

import com.java.fashionshop.entity.ShippingTrackingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for ShippingTrackingEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface ShippingTrackingRepository extends JpaRepository<ShippingTrackingEntity, Integer> {
    
    /**
     * Tìm shipping tracking theo order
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
