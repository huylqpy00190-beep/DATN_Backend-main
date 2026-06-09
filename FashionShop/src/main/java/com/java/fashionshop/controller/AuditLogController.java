package com.java.fashionshop.controller;

import com.java.fashionshop.entity.AuditLogEntity;
import com.java.fashionshop.jpa.JpaAuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller quản lý Audit Logs
 * Chỉ dành cho Admin và Super Admin
 */
@RestController
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class AuditLogController {
    
    private final JpaAuditLog jpaAuditLog;
    
    /**
     * Lấy danh sách audit logs có phân trang và filter
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Integer changedBy,
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("changedAt").descending());
        Page<AuditLogEntity> auditPage;
        
        if (entityName != null && action != null) {
            auditPage = jpaAuditLog.findByEntityNameAndAction(entityName, action, pageable);
        } else if (entityName != null) {
            auditPage = jpaAuditLog.findByEntityName(entityName, pageable);
        } else if (changedBy != null) {
            auditPage = jpaAuditLog.findByChangedBy(changedBy, pageable);
        } else if (startDate != null && endDate != null) {
            auditPage = jpaAuditLog.findByChangedAtBetween(startDate, endDate, pageable);
        } else {
            auditPage = jpaAuditLog.findAll(pageable);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("logs", auditPage.getContent());
        response.put("currentPage", auditPage.getNumber());
        response.put("totalItems", auditPage.getTotalElements());
        response.put("totalPages", auditPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Lấy chi tiết audit log theo ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuditLogEntity> getAuditLogById(@PathVariable Long id) {
        return jpaAuditLog.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Lấy audit logs theo entity và entityId
     */
    @GetMapping("/entity/{entityName}/{entityId}")
    public ResponseEntity<List<AuditLogEntity>> getAuditLogsByEntity(
            @PathVariable String entityName,
            @PathVariable Long entityId
    ) {
        List<AuditLogEntity> logs = jpaAuditLog.findByEntityNameAndEntityIdOrderByChangedAtDesc(
                entityName, entityId
        );
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Lấy audit logs theo user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<AuditLogEntity>> getAuditLogsByUser(
            @PathVariable Integer userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("changedAt").descending());
        Page<AuditLogEntity> logs = jpaAuditLog.findByChangedBy(userId, pageable);
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Lấy audit logs theo action type
     */
    @GetMapping("/action/{action}")
    public ResponseEntity<Page<AuditLogEntity>> getAuditLogsByAction(
            @PathVariable String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("changedAt").descending());
        Page<AuditLogEntity> logs = jpaAuditLog.findByAction(action, pageable);
        return ResponseEntity.ok(logs);
    }
    
    /**
     * Thống kê audit logs
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate
    ) {
        Map<String, Object> stats = new HashMap<>();
        
        if (startDate != null && endDate != null) {
            stats.put("totalLogs", jpaAuditLog.countByChangedAtBetween(startDate, endDate));
        } else {
            stats.put("totalLogs", jpaAuditLog.count());
        }
        
        // Có thể thêm các thống kê khác
        stats.put("periodStart", startDate);
        stats.put("periodEnd", endDate);
        
        return ResponseEntity.ok(stats);
    }
}
