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
 * @deprecated Use JpaWishlist instead
 * Legacy repository for backward compatibility
 */
@Deprecated
public interface JpaFavorite extends JpaRepository<WishlistEntity, Integer> {
    Optional<WishlistEntity> findByUserAndProduct(UserEntity user, ProductEntity product);
    List<WishlistEntity> findByUser(UserEntity user);
    
    @Query("SELECT COUNT(w) FROM WishlistEntity w WHERE w.product.productId = :productId")
    Long countByProductId(@Param("productId") Integer productId);
}
