package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.AuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository cho AuditLogEntity
 * 
 * @author Kiro AI Assistant
 */
@Repository
public interface JpaAuditLog extends JpaRepository<AuditLogEntity, Long> {
    
    /**
     * Tìm audit logs theo entity name
     */
    Page<AuditLogEntity> findByEntityName(String entityName, Pageable pageable);
    
    /**
     * Tìm audit logs theo entity name và action
     */
    Page<AuditLogEntity> findByEntityNameAndAction(String entityName, String action, Pageable pageable);
    
    /**
     * Tìm audit logs theo entity name và entity ID
     */
    List<AuditLogEntity> findByEntityNameAndEntityIdOrderByChangedAtDesc(String entityName, Long entityId);
    
    /**
     * Tìm audit logs theo user đã thay đổi
     */
    Page<AuditLogEntity> findByChangedBy(Integer changedBy, Pageable pageable);
    
    /**
     * Tìm audit logs theo user với sắp xếp theo thời gian
     */
    Page<AuditLogEntity> findByChangedByOrderByChangedAtDesc(Integer changedBy, Pageable pageable);
    
    /**
     * Tìm audit logs theo user và khoảng thời gian
     */
    Page<AuditLogEntity> findByChangedByAndChangedAtBetween(Integer changedBy, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Đếm số audit logs theo user
     */
    Long countByChangedBy(Integer changedBy);
    
    /**
     * Tìm audit logs theo action
     */
    Page<AuditLogEntity> findByAction(String action, Pageable pageable);
    
    /**
     * Tìm audit logs theo action với sắp xếp
     */
    Page<AuditLogEntity> findByActionOrderByChangedAtDesc(String action, Pageable pageable);
    
    /**
     * Tìm audit logs trong khoảng thời gian
     */
    Page<AuditLogEntity> findByChangedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Tìm audit logs trong khoảng thời gian với sắp xếp
     */
    Page<AuditLogEntity> findByChangedAtBetweenOrderByChangedAtDesc(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Đếm số lượng audit logs trong khoảng thời gian
     */
    Long countByChangedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Xóa audit logs cũ hơn một ngày nhất định
     */
    void deleteByChangedAtBefore(LocalDateTime date);
}
