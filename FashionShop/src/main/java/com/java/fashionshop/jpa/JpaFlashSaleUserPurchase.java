package com.java.fashionshop.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.FlashSaleUserPurchaseEntity;

@Repository
public interface JpaFlashSaleUserPurchase extends JpaRepository<FlashSaleUserPurchaseEntity, Integer> {
    
    Optional<FlashSaleUserPurchaseEntity> findByFlashSaleProduct_FlashSaleProductIdAndUser_UserId(
        Integer flashSaleProductId, 
        Integer userId
    );
    
    List<FlashSaleUserPurchaseEntity> findByUser_UserId(Integer userId);
    
    List<FlashSaleUserPurchaseEntity> findByFlashSale_FlashSaleId(Integer flashSaleId);
    
    @Query("SELECT fsup FROM FlashSaleUserPurchaseEntity fsup " +
           "WHERE fsup.user.userId = :userId " +
           "AND fsup.flashSale.flashSaleId = :flashSaleId")
    List<FlashSaleUserPurchaseEntity> findByUserIdAndFlashSaleId(
        @Param("userId") Integer userId,
        @Param("flashSaleId") Integer flashSaleId
    );
    
    @Query("SELECT SUM(fsup.purchasedQuantity) FROM FlashSaleUserPurchaseEntity fsup " +
           "WHERE fsup.flashSaleProduct.flashSaleProductId = :flashSaleProductId " +
           "AND fsup.user.userId = :userId")
    Integer sumPurchasedQuantityByProductAndUser(
        @Param("flashSaleProductId") Integer flashSaleProductId,
        @Param("userId") Integer userId
    );
}
