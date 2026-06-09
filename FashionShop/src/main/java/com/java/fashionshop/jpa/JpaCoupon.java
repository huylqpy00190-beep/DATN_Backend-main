package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.CouponEntity;
import com.java.fashionshop.enums.CouponType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for CouponEntity
 * Maps to coupons table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaCoupon extends JpaRepository<CouponEntity, Integer> {
    
    /**
     * Tìm coupon theo code
     */
    Optional<CouponEntity> findByCouponCode(String couponCode);
    
    /**
     * Tìm coupon active theo code
     */
    @Query("SELECT c FROM CouponEntity c " +
           "WHERE c.couponCode = :code " +
           "AND c.isActive = true " +
           "AND c.startDate <= :now " +
           "AND c.endDate >= :now")
    Optional<CouponEntity> findActiveCouponByCode(String code, LocalDateTime now);
    
    /**
     * Tìm tất cả coupon active
     */
    @Query("SELECT c FROM CouponEntity c " +
           "WHERE c.isActive = true " +
           "AND c.startDate <= :now " +
           "AND c.endDate >= :now")
    List<CouponEntity> findAllActiveCoupons(LocalDateTime now);
    
    /**
     * Tìm coupon theo type
     */
    List<CouponEntity> findByCouponType(CouponType couponType);
    
    /**
     * Kiểm tra coupon đã tồn tại
     */
    boolean existsByCouponCode(String couponCode);
    
    /**
     * Tìm coupon còn số lượng sử dụng
     */
    @Query("SELECT c FROM CouponEntity c " +
           "WHERE c.isActive = true " +
           "AND c.startDate <= :now " +
           "AND c.endDate >= :now " +
           "AND (c.usageLimit IS NULL OR c.usedCount < c.usageLimit)")
    List<CouponEntity> findAvailableCoupons(LocalDateTime now);
}
