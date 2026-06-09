package com.java.fashionshop.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.FlashSaleOrderEntity;

@Repository
public interface JpaFlashSaleOrder extends JpaRepository<FlashSaleOrderEntity, Integer> {
    
    List<FlashSaleOrderEntity> findByUser_UserId(Integer userId);
    
    List<FlashSaleOrderEntity> findByUser_UserIdOrderByCreatedAtDesc(Integer userId);
    
    List<FlashSaleOrderEntity> findByFlashSale_FlashSaleId(Integer flashSaleId);
    
    List<FlashSaleOrderEntity> findByFlashSaleProduct_FlashSaleProductId(Integer flashSaleProductId);
    
    @Query("SELECT fso FROM FlashSaleOrderEntity fso " +
           "WHERE fso.user.userId = :userId " +
           "AND fso.flashSale.flashSaleId = :flashSaleId")
    List<FlashSaleOrderEntity> findByUserIdAndFlashSaleId(
        @Param("userId") Integer userId,
        @Param("flashSaleId") Integer flashSaleId
    );
    
    // Count all orders for a flash sale (no status filter since entity doesn't have status field)
    Long countByFlashSale_FlashSaleId(Integer flashSaleId);
    
    Long countByFlashSaleProduct_FlashSaleProductId(Integer flashSaleProductId);
    
    @Query("SELECT SUM(fso.quantity) FROM FlashSaleOrderEntity fso " +
           "WHERE fso.flashSale.flashSaleId = :flashSaleId")
    Long sumQuantityByFlashSaleId(@Param("flashSaleId") Integer flashSaleId);
}
