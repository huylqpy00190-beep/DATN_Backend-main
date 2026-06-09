package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.OrderAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * JPA Repository for OrderAddressEntity
 * Maps to order_addresses table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaOrderAddress extends JpaRepository<OrderAddressEntity, Integer> {
    
    /**
     * Tìm địa chỉ theo order ID
     */
    Optional<OrderAddressEntity> findByOrder_OrderId(Integer orderId);
    
    /**
     * Xóa địa chỉ theo order ID
     */
    void deleteByOrder_OrderId(Integer orderId);
}
