package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.fashionshop.entity.CartItemEntity;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for CartItemEntity
 * Maps to cart_items table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaCartItem extends JpaRepository<CartItemEntity, Integer> {
    
    /**
     * Tìm cart item theo cart và product variant
     */
    Optional<CartItemEntity> findByCart_CartIdAndProductVariant_ProductVariantId(Integer cartId, Integer productVariantId);

    /**
     * Tìm tất cả cart item của cart
     */
    List<CartItemEntity> findByCart_CartId(Integer cartId);
    
    /**
     * Đếm số lượng item trong cart của user
     */
    @Query("""
            SELECT COUNT(ci)
            FROM CartItemEntity ci
            WHERE ci.cart.user.userId = :userId
            """)
    Integer countItemsByUserId(@Param("userId") Integer userId);
    
    /**
     * Đếm số lượng product đang trong cart
     */
    @Query("SELECT SUM(ci.quantity) FROM CartItemEntity ci " +
           "WHERE ci.productVariant.product.productId = :productId")
    Integer countByProductId(@Param("productId") Integer productId);
    
    /**
     * Xóa tất cả item trong cart
     */
    void deleteByCart_CartId(Integer cartId);
    
    /**
     * Tính tổng giá trị cart
     */
    @Query("SELECT SUM(ci.quantity * ci.productVariant.price) FROM CartItemEntity ci WHERE ci.cart.cartId = :cartId")
    Double calculateCartTotal(@Param("cartId") Integer cartId);
}
