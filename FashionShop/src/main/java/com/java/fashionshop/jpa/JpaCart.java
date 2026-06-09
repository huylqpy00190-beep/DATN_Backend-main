package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.java.fashionshop.entity.CartEntity;

import java.util.Optional;

public interface JpaCart extends JpaRepository<CartEntity, Integer> {
    Optional<CartEntity> findByUserUserId(Integer userId);

    @Query("""
            SELECT DISTINCT c
            FROM CartEntity c
            LEFT JOIN FETCH c.cartItems ci
            LEFT JOIN FETCH ci.productVariant pv
            LEFT JOIN FETCH pv.product p
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH pv.size
            LEFT JOIN FETCH pv.color
            WHERE c.user.userId = :userId
            """)
    Optional<CartEntity> findDetailedCartByUserId(@Param("userId") Integer userId);
}
