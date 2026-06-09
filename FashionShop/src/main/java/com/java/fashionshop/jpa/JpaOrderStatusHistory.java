package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.OrderStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * JPA Repository for OrderStatusHistoryEntity
 * Maps to order_status_history table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaOrderStatusHistory extends JpaRepository<OrderStatusHistoryEntity, Integer> {
    
    /**
     * Tìm lịch sử thay đổi status của order
     */
    List<OrderStatusHistoryEntity> findByOrder_OrderIdOrderByCreatedAtAsc(Integer orderId);
    
    /**
     * Tìm lịch sử theo user thực hiện
     */
    List<OrderStatusHistoryEntity> findByUpdatedBy_UserIdOrderByCreatedAtDesc(Integer userId);
    
    /**
     * Đếm số lần thay đổi status
     */
    long countByOrder_OrderId(Integer orderId);
}
