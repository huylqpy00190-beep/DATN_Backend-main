package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.fashionshop.entity.CartItemEntity;

import java.util.List;
import java.util.Optional;

/**
 * @deprecated Use JpaCartItem instead
 * Legacy repository for backward compatibility
 */
@Deprecated
public interface JpaCartDetail extends JpaRepository<CartItemEntity, Integer> {
    
    Optional<CartItemEntity> findByCart_CartIdAndProductVariant_ProductVariantId(Integer cartId, Integer productVariantId);

    @Query("""
            SELECT COUNT(ci)
            FROM CartItemEntity ci
            WHERE ci.cart.user.userId = :userId
            """)
    Integer countItemsByUserId(@Param("userId") Integer userId);
    
    @Query("SELECT SUM(ci.quantity) FROM CartItemEntity ci " +
           "WHERE ci.productVariant.product.productId = :productId")
    Integer countByProductId(@Param("productId") Integer productId);
    
    List<CartItemEntity> findByCart_CartId(Integer cartId);
}
