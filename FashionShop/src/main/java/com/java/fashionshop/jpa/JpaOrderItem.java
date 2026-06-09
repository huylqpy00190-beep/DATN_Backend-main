package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.fashionshop.entity.OrderItemEntity;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for OrderItemEntity
 * Maps to order_items table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaOrderItem extends JpaRepository<OrderItemEntity, Integer> {
    
    /**
     * Tìm tất cả order items của một order
     */
    List<OrderItemEntity> findByOrder_OrderId(Integer orderId);
    
    /**
     * Tìm order item chưa được review theo product và user
     */
    @Query("""
        SELECT oi
        FROM OrderItemEntity oi
        JOIN oi.order o
        WHERE oi.productVariant.product.productId = :productId
          AND o.user.userId = :userId
          AND NOT EXISTS (
              SELECT 1 FROM ReviewEntity r 
              WHERE r.orderItem.orderItemId = oi.orderItemId
          )
        ORDER BY o.createdAt DESC
    """)
    Optional<OrderItemEntity> findUnreviewedOrderItemByProductIdAndUserId(
        @Param("productId") Integer productId,
        @Param("userId") Integer userId
    );
    
    /**
     * Tính tổng số lượng đã bán của product
     */
    @Query("""
        SELECT SUM(oi.quantity)
        FROM OrderItemEntity oi
        JOIN oi.order o
        WHERE oi.productVariant.product.productId = :productId
          AND o.orderStatus IN ('DELIVERED', 'COMPLETED')
    """)
    Long getTotalSoldQuantityByProductId(@Param("productId") Integer productId);
    
    /**
     * Tìm các order item theo product variant
     */
    List<OrderItemEntity> findByProductVariant_ProductVariantId(Integer productVariantId);
    
    /**
     * Tính tổng doanh thu của product
     */
    @Query("SELECT SUM(oi.finalAmount) FROM OrderItemEntity oi " +
           "JOIN oi.order o " +
           "WHERE oi.productVariant.product.productId = :productId " +
           "AND o.orderStatus = 'DELIVERED'")
    Double getTotalRevenueByProductId(@Param("productId") Integer productId);
}
