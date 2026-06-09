package com.java.fashionshop.repository;

import com.java.fashionshop.entity.OrderStatusHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for OrderStatusHistoryEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistoryEntity, Integer> {
    
    /**
     * Tìm lịch sử thay đổi trạng thái của order
     */
    List<OrderStatusHistoryEntity> findByOrder_OrderIdOrderByCreatedAtAsc(Integer orderId);
    
    /**
     * Tìm lịch sử theo user thực hiện
     */
    List<OrderStatusHistoryEntity> findByUpdatedBy_UserIdOrderByCreatedAtDesc(Integer userId);
    
    /**
     * Đếm số lần thay đổi status của order
     */
    long countByOrder_OrderId(Integer orderId);
}
