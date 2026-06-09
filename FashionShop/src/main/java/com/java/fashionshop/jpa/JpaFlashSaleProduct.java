package com.java.fashionshop.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.FlashSaleProductEntity;

import jakarta.persistence.LockModeType;

@Repository
public interface JpaFlashSaleProduct extends JpaRepository<FlashSaleProductEntity, Integer> {
    
    List<FlashSaleProductEntity> findByFlashSale_FlashSaleId(Integer flashSaleId);
    
    List<FlashSaleProductEntity> findByFlashSale_FlashSaleIdAndIsActiveTrue(Integer flashSaleId);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT fsp FROM FlashSaleProductEntity fsp WHERE fsp.flashSaleProductId = :id")
    Optional<FlashSaleProductEntity> findByIdWithLock(@Param("id") Integer id);
    
    @Query("SELECT fsp FROM FlashSaleProductEntity fsp " +
           "WHERE fsp.flashSale.status = 'ACTIVE' " +
           "AND fsp.flashSale.isEnabled = true " +
           "AND fsp.isActive = true " +
           "AND fsp.remainingQuantity > 0 " +
           "ORDER BY fsp.createdAt DESC")
    List<FlashSaleProductEntity> findAvailableProducts();
    
    @Query("SELECT fsp FROM FlashSaleProductEntity fsp " +
           "WHERE fsp.flashSale.flashSaleId = :flashSaleId " +
           "AND fsp.isActive = true " +
           "ORDER BY fsp.createdAt DESC")
    List<FlashSaleProductEntity> findActiveProductsByFlashSaleId(@Param("flashSaleId") Integer flashSaleId);
    
    @Query("SELECT fsp FROM FlashSaleProductEntity fsp " +
           "WHERE fsp.productVariant.productVariantId = :variantId " +
           "AND fsp.flashSale.status = 'ACTIVE' " +
           "AND fsp.flashSale.isEnabled = true " +
           "AND fsp.isActive = true")
    Optional<FlashSaleProductEntity> findActiveByProductVariantId(@Param("variantId") Integer variantId);
    
    boolean existsByFlashSale_FlashSaleIdAndProductVariant_ProductVariantId(
        Integer flashSaleId, 
        Integer productVariantId
    );
    
    @Query("SELECT COUNT(fsp) FROM FlashSaleProductEntity fsp " +
           "WHERE fsp.flashSale.flashSaleId = :flashSaleId")
    Long countByFlashSaleId(@Param("flashSaleId") Integer flashSaleId);
    
    @Query("SELECT SUM(fsp.soldQuantity) FROM FlashSaleProductEntity fsp " +
           "WHERE fsp.flashSale.flashSaleId = :flashSaleId")
    Long sumSoldQuantityByFlashSaleId(@Param("flashSaleId") Integer flashSaleId);
}
