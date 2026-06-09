package com.java.fashionshop.repository;

import com.java.fashionshop.entity.CouponUsageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for CouponUsageEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsageEntity, Integer> {
    
    /**
     * Tìm usage theo order
     */
    Optional<CouponUsageEntity> findByOrder_OrderId(Integer orderId);
    
    /**
     * Tìm usage của user cho coupon cụ thể
     */
    List<CouponUsageEntity> findByCoupon_CouponIdAndUser_UserId(Integer couponId, Integer userId);
    
    /**
     * Đếm số lần user sử dụng coupon
     */
    long countByCoupon_CouponIdAndUser_UserId(Integer couponId, Integer userId);
    
    /**
     * Tìm tất cả usage của coupon
     */
    List<CouponUsageEntity> findByCoupon_CouponIdOrderByUsedAtDesc(Integer couponId);
    
    /**
     * Tìm lịch sử sử dụng coupon của user
     */
    List<CouponUsageEntity> findByUser_UserIdOrderByUsedAtDesc(Integer userId);
    
    /**
     * Kiểm tra user đã sử dụng coupon chưa
     */
    boolean existsByCoupon_CouponIdAndUser_UserId(Integer couponId, Integer userId);
    
    /**
     * Tính tổng tiền giảm giá theo coupon
     */
    @Query("SELECT SUM(cu.discountAmount) FROM CouponUsageEntity cu WHERE cu.coupon.couponId = :couponId")
    Double getTotalDiscountByCoupon(Integer couponId);
}
