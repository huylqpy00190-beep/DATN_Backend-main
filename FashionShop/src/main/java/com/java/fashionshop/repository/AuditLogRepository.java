package com.java.fashionshop.repository;

import com.java.fashionshop.entity.AuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository cho AuditLogEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {
    
    /**
     * Tìm audit log theo user
     */
    Page<AuditLogEntity> findByChangedByOrderByChangedAtDesc(Integer changedBy, Pageable pageable);
    
    /**
     * Tìm audit log theo action
     */
    Page<AuditLogEntity> findByActionOrderByChangedAtDesc(String action, Pageable pageable);
    
    /**
     * Tìm audit log theo entity và record
     */
    List<AuditLogEntity> findByEntityNameAndEntityIdOrderByChangedAtDesc(String entityName, Long entityId);
    
    /**
     * Tìm audit log theo khoảng thời gian
     */
    Page<AuditLogEntity> findByChangedAtBetweenOrderByChangedAtDesc(
        LocalDateTime startDate, 
        LocalDateTime endDate, 
        Pageable pageable
    );
    
    /**
     * Tìm audit log theo user và action
     */
    Page<AuditLogEntity> findByChangedByAndActionOrderByChangedAtDesc(
        Integer changedBy, 
        String action, 
        Pageable pageable
    );
    
    /**
     * Tìm audit log theo user và khoảng thời gian
     */
    Page<AuditLogEntity> findByChangedByAndChangedAtBetween(
        Integer changedBy,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Pageable pageable
    );
    
    /**
     * Đếm số lượng audit log theo user
     */
    Long countByChangedBy(Integer changedBy);
    
    /**
     * Đếm số lượng audit log theo action
     */
    Long countByAction(String action);
}
