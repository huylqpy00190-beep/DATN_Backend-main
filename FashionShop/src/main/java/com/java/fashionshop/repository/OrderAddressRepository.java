package com.java.fashionshop.repository;

import com.java.fashionshop.entity.OrderAddressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for OrderAddressEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface OrderAddressRepository extends JpaRepository<OrderAddressEntity, Integer> {
    
    /**
     * Tìm địa chỉ theo order ID
     */
    Optional<OrderAddressEntity> findByOrder_OrderId(Integer orderId);
    
    /**
     * Xóa địa chỉ theo order ID
     */
    void deleteByOrder_OrderId(Integer orderId);
}
