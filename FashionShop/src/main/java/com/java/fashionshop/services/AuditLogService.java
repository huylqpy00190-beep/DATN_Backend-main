package com.java.fashionshop.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.java.fashionshop.dto.AuditLogDTO;
import com.java.fashionshop.dto.CreateAuditLogRequest;
import com.java.fashionshop.entity.AuditLogEntity;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service cho Audit Log
 * Ghi lại toàn bộ thao tác quan trọng của Admin và Super Admin
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {
    
    private final AuditLogRepository auditLogRepository;
    private final JpaUser userRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * Tạo audit log
     */
    @Transactional
    public AuditLogDTO createAuditLog(CreateAuditLogRequest request) {
        UserEntity user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> ApiException.notFound("User không tồn tại"));
        
        AuditLogEntity entity = AuditLogEntity.builder()
            .changedBy(user.getUserId())
            .action(request.getAction())
            .entityName(request.getTableName())
            .entityId(Long.valueOf(request.getRecordId()))
            .oldValue(request.getOldData())
            .newValue(request.getNewData())
            .ipAddress(request.getIpAddress())
            .userAgent(request.getUserAgent())
            .build();
        
        AuditLogEntity saved = auditLogRepository.save(entity);
        log.info("Created audit log: {} - {} - {} - {}", 
            user.getFullName(), request.getAction(), request.getTableName(), request.getRecordId());
        
        return convertToDTO(saved);
    }
    
    /**
     * Tạo audit log từ object (tự động serialize thành JSON)
     */
    @Transactional
    public void logAction(Integer userId, String action, String tableName, 
                         Integer recordId, Object oldData, Object newData,
                         String ipAddress, String userAgent) {
        try {
            String oldDataJson = oldData != null ? objectMapper.writeValueAsString(oldData) : null;
            String newDataJson = newData != null ? objectMapper.writeValueAsString(newData) : null;
            
            CreateAuditLogRequest request = CreateAuditLogRequest.builder()
                .userId(userId)
                .action(action)
                .tableName(tableName)
                .recordId(recordId)
                .oldData(oldDataJson)
                .newData(newDataJson)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
            
            createAuditLog(request);
        } catch (Exception e) {
            log.error("Failed to create audit log", e);
            // Không throw exception để không ảnh hưởng business logic
        }
    }
    
    /**
     * Lấy danh sách audit log (phân trang)
     */
    @Transactional(readOnly = true)
    public Page<AuditLogDTO> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy audit log theo user
     */
    @Transactional(readOnly = true)
    public Page<AuditLogDTO> getAuditLogsByUser(Integer userId, Pageable pageable) {
        return auditLogRepository.findByChangedByOrderByChangedAtDesc(userId, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy audit log theo action
     */
    @Transactional(readOnly = true)
    public Page<AuditLogDTO> getAuditLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByActionOrderByChangedAtDesc(action, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy audit log theo table và record
     */
    @Transactional(readOnly = true)
    public List<AuditLogDTO> getAuditLogsByTableAndRecord(String tableName, Integer recordId) {
        return auditLogRepository.findByEntityNameAndEntityIdOrderByChangedAtDesc(tableName, Long.valueOf(recordId))
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy audit log theo khoảng thời gian
     */
    @Transactional(readOnly = true)
    public Page<AuditLogDTO> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByChangedAtBetweenOrderByChangedAtDesc(startDate, endDate, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy audit log theo user và khoảng thời gian
     */
    @Transactional(readOnly = true)
    public Page<AuditLogDTO> getAuditLogsByUserAndDateRange(Integer userId, LocalDateTime startDate, 
                                                            LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByChangedByAndChangedAtBetween(userId, startDate, endDate, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Đếm số lượng audit log theo user
     */
    @Transactional(readOnly = true)
    public Long countByUser(Integer userId) {
        return auditLogRepository.countByChangedBy(userId);
    }
    
    /**
     * Đếm số lượng audit log theo action
     */
    @Transactional(readOnly = true)
    public Long countByAction(String action) {
        return auditLogRepository.countByAction(action);
    }
    
    /**
     * Convert Entity to DTO
     */
    private AuditLogDTO convertToDTO(AuditLogEntity entity) {
        return AuditLogDTO.builder()
            .auditId(entity.getLogId())
            .userId(entity.getChangedBy() != null ? entity.getChangedBy().intValue() : null)
            .userFullName(entity.getChangedByUser() != null ? entity.getChangedByUser().getFullName() : null)
            .action(entity.getAction())
            .tableName(entity.getEntityName())
            .recordId(entity.getEntityId() != null ? entity.getEntityId().intValue() : null)
            .oldData(entity.getOldValue())
            .newData(entity.getNewValue())
            .ipAddress(entity.getIpAddress())
            .userAgent(entity.getUserAgent())
            .createdAt(entity.getChangedAt())
            .build();
    }
}
