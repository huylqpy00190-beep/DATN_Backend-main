package com.java.fashionshop.jpa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.FlashSaleEntity;
import com.java.fashionshop.enums.FlashSaleStatus;

@Repository
public interface JpaFlashSale extends JpaRepository<FlashSaleEntity, Integer> {
    
    List<FlashSaleEntity> findByStatus(FlashSaleStatus status);
    
    List<FlashSaleEntity> findByIsEnabledTrue();
    
    List<FlashSaleEntity> findByIsEnabledTrueOrderByStartTimeDesc();
    
    @Query("SELECT fs FROM FlashSaleEntity fs " +
           "WHERE fs.status = 'ACTIVE' " +
           "AND fs.isEnabled = true " +
           "AND fs.startTime <= :now " +
           "AND fs.endTime >= :now " +
           "ORDER BY fs.startTime ASC")
    List<FlashSaleEntity> findActiveFlashSales(@Param("now") LocalDateTime now);
    
    @Query("SELECT fs FROM FlashSaleEntity fs " +
           "WHERE fs.status = 'UPCOMING' " +
           "AND fs.isEnabled = true " +
           "AND fs.startTime > :now " +
           "ORDER BY fs.startTime ASC")
    List<FlashSaleEntity> findUpcomingFlashSales(@Param("now") LocalDateTime now);
    
    @Query("SELECT fs FROM FlashSaleEntity fs " +
           "WHERE fs.isEnabled = true " +
           "AND ((fs.status = 'ACTIVE' AND fs.startTime <= :now AND fs.endTime >= :now) " +
           "OR (fs.status = 'UPCOMING' AND fs.startTime > :now)) " +
           "ORDER BY fs.startTime ASC")
    List<FlashSaleEntity> findActiveAndUpcomingFlashSales(@Param("now") LocalDateTime now);
    
    @Query("SELECT fs FROM FlashSaleEntity fs " +
           "WHERE (fs.status = 'UPCOMING' AND :now >= fs.startTime) " +
           "OR (fs.status = 'ACTIVE' AND :now >= fs.endTime)")
    List<FlashSaleEntity> findFlashSalesNeedingStatusUpdate(@Param("now") LocalDateTime now);
    
    Optional<FlashSaleEntity> findByFlashSaleIdAndIsEnabledTrue(Integer flashSaleId);
}
