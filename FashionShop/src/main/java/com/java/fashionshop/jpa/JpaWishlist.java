package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.WishlistEntity;
import com.java.fashionshop.entity.ProductEntity;
import com.java.fashionshop.entity.UserEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for WishlistEntity
 * Maps to wishlists table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaWishlist extends JpaRepository<WishlistEntity, Integer> {
    
    /**
     * Tìm wishlist item theo user và product
     */
    Optional<WishlistEntity> findByUserAndProduct(UserEntity user, ProductEntity product);
    
    /**
     * Tìm tất cả wishlist của user
     */
    List<WishlistEntity> findByUser(UserEntity user);
    
    /**
     * Tìm wishlist theo user ID
     */
    List<WishlistEntity> findByUser_UserIdOrderByAddedAtDesc(Integer userId);
    
    /**
     * Đếm số lượng người yêu thích product
     */
    @Query("SELECT COUNT(w) FROM WishlistEntity w WHERE w.product.productId = :productId")
    Long countByProductId(@Param("productId") Integer productId);
    
    /**
     * Kiểm tra user đã yêu thích product chưa
     */
    boolean existsByUser_UserIdAndProduct_ProductId(Integer userId, Integer productId);
    
    /**
     * Xóa wishlist item
     */
    void deleteByUser_UserIdAndProduct_ProductId(Integer userId, Integer productId);
}
