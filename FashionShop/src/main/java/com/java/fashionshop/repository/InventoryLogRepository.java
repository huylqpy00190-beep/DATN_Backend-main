package com.java.fashionshop.repository;

import com.java.fashionshop.entity.InventoryLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository cho InventoryLogEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLogEntity, Long> {
    
    /**
     * Tìm inventory log theo product variant
     */
    Page<InventoryLogEntity> findByProductVariant_ProductVariantIdOrderByCreatedAtDesc(
        Integer productVariantId,
        Pageable pageable
    );
    
    /**
     * Tìm inventory log theo reason
     */
    Page<InventoryLogEntity> findByReasonOrderByCreatedAtDesc(String reason, Pageable pageable);
    
    /**
     * Tìm inventory log theo reference
     */
    List<InventoryLogEntity> findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(
        String referenceType,
        Integer referenceId
    );
    
    /**
     * Tìm inventory log theo khoảng thời gian
     */
    Page<InventoryLogEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(
        LocalDateTime startDate,
        LocalDateTime endDate,
        Pageable pageable
    );
    
    /**
     * Tìm inventory log theo product variant và reason
     */
    Page<InventoryLogEntity> findByProductVariant_ProductVariantIdAndReasonOrderByCreatedAtDesc(
        Integer productVariantId,
        String reason,
        Pageable pageable
    );
    
    /**
     * Tìm inventory log theo created by
     */
    Page<InventoryLogEntity> findByCreatedBy_UserIdOrderByCreatedAtDesc(
        Integer userId,
        Pageable pageable
    );
    
    /**
     * Đếm số lượng log theo product variant
     */
    Long countByProductVariant_ProductVariantId(Integer productVariantId);
    
    /**
     * Đếm số lượng log theo reason
     */
    Long countByReason(String reason);
    
    /**
     * Tính tổng stock change theo product variant
     */
    @Query("SELECT SUM(i.stockChange) FROM InventoryLogEntity i " +
           "WHERE i.productVariant.productVariantId = :productVariantId")
    Integer sumStockChangeByProductVariantId(@Param("productVariantId") Integer productVariantId);
    
    /**
     * Tính tổng stock change theo product variant và reason
     */
    @Query("SELECT SUM(i.stockChange) FROM InventoryLogEntity i " +
           "WHERE i.productVariant.productVariantId = :productVariantId " +
           "AND i.reason = :reason")
    Integer sumStockChangeByProductVariantIdAndReason(
        @Param("productVariantId") Integer productVariantId,
        @Param("reason") String reason
    );
    
    /**
     * Lấy log gần nhất của product variant
     */
    InventoryLogEntity findFirstByProductVariant_ProductVariantIdOrderByCreatedAtDesc(
        Integer productVariantId
    );
}
