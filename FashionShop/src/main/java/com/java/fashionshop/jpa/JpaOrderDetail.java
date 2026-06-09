package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.java.fashionshop.entity.OrderItemEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @deprecated Use JpaOrderItem instead
 * Legacy repository for backward compatibility
 */
@Deprecated
public interface JpaOrderDetail extends JpaRepository<OrderItemEntity, Integer> {
    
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
    Optional<OrderItemEntity> findUnreviewedOrderDetailByProductIdAndUserId(
            @Param("productId") Integer productId,
            @Param("userId") Integer userId);
    
    @Query("""
            SELECT SUM(oi.quantity)
            FROM OrderItemEntity oi
            JOIN oi.order o
            WHERE oi.productVariant.product.productId = :productId
              AND o.orderStatus IN ('DELIVERED', 'COMPLETED')
        """)
    Long getTotalSoldQuantityByProductId(@Param("productId") Integer productId);

    List<OrderItemEntity> findByOrder_OrderId(Integer orderId);
}
