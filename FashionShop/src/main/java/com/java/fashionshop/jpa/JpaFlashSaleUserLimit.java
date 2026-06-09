package com.java.fashionshop.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.FlashSaleUserLimitEntity;

/**
 * JPA Repository for FlashSaleUserLimitEntity
 * Maps to flash_sale_user_limits table
 * Tracks user purchase limits per flash sale product
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Repository
public interface JpaFlashSaleUserLimit extends JpaRepository<FlashSaleUserLimitEntity, Integer> {
    
    /**
     * Tìm user limit theo flash sale product và user
     */
    Optional<FlashSaleUserLimitEntity> findByFlashSaleProduct_FlashSaleProductIdAndUser_UserId(
        Integer flashSaleProductId, 
        Integer userId
    );
    
    /**
     * Tìm tất cả purchase limit của user trong flash sale
     */
    List<FlashSaleUserLimitEntity> findByFlashSale_FlashSaleIdAndUser_UserId(
        Integer flashSaleId,
        Integer userId
    );
    
    /**
     * Tìm tất cả user đã mua product trong flash sale
     */
    List<FlashSaleUserLimitEntity> findByFlashSaleProduct_FlashSaleProductId(Integer flashSaleProductId);
    
    /**
     * Lấy tổng số lượng đã mua của user cho flash sale product
     */
    @Query("SELECT COALESCE(fsul.purchasedQuantity, 0) FROM FlashSaleUserLimitEntity fsul " +
           "WHERE fsul.flashSaleProduct.flashSaleProductId = :flashSaleProductId " +
           "AND fsul.user.userId = :userId")
    Integer getPurchasedQuantityByProductAndUser(
        @Param("flashSaleProductId") Integer flashSaleProductId,
        @Param("userId") Integer userId
    );
    
    /**
     * Kiểm tra user đã mua flash sale product chưa
     */
    boolean existsByFlashSaleProduct_FlashSaleProductIdAndUser_UserId(
        Integer flashSaleProductId,
        Integer userId
    );
    
    /**
     * Tìm top users mua nhiều nhất trong flash sale
     */
    @Query("SELECT fsul FROM FlashSaleUserLimitEntity fsul " +
           "WHERE fsul.flashSale.flashSaleId = :flashSaleId " +
           "ORDER BY fsul.purchasedQuantity DESC")
    List<FlashSaleUserLimitEntity> findTopBuyersByFlashSale(@Param("flashSaleId") Integer flashSaleId);
}
