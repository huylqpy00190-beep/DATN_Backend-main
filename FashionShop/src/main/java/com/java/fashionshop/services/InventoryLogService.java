package com.java.fashionshop.services;

import com.java.fashionshop.dto.CreateInventoryLogRequest;
import com.java.fashionshop.dto.InventoryLogDTO;
import com.java.fashionshop.entity.InventoryLogEntity;
import com.java.fashionshop.entity.ProductVariantEntity;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.repository.InventoryLogRepository;
import com.java.fashionshop.jpa.JpaProductVariant;
import com.java.fashionshop.jpa.JpaUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service cho Inventory Log
 * Theo dõi lịch sử nhập xuất tồn kho
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryLogService {
    
    private final InventoryLogRepository inventoryLogRepository;
    private final JpaProductVariant productVariantRepository;
    private final JpaUser userRepository;
    
    /**
     * Tạo inventory log
     */
    @Transactional
    public InventoryLogDTO createInventoryLog(CreateInventoryLogRequest request) {
        ProductVariantEntity productVariant = productVariantRepository.findById(request.getProductVariantId())
            .orElseThrow(() -> ApiException.notFound("Product variant không tồn tại"));
        
        UserEntity createdBy = null;
        if (request.getCreatedBy() != null) {
            createdBy = userRepository.findById(request.getCreatedBy())
                .orElse(null);
        }
        
        InventoryLogEntity entity = InventoryLogEntity.builder()
            .productVariant(productVariant)
            .stockBefore(request.getStockBefore())
            .stockChange(request.getStockChange())
            .stockAfter(request.getStockAfter())
            .reason(request.getReason())
            .referenceType(request.getReferenceType())
            .referenceId(request.getReferenceId())
            .note(request.getNote())
            .createdBy(createdBy)
            .build();
        
        InventoryLogEntity saved = inventoryLogRepository.save(entity);
        log.info("Created inventory log: {} - {} - {} -> {}", 
            productVariant.getProductVariantId(), request.getReason(), 
            request.getStockBefore(), request.getStockAfter());
        
        return convertToDTO(saved);
    }
    
    /**
     * Tạo inventory log (helper method)
     */
    @Transactional
    public void logInventoryChange(Integer productVariantId, Integer stockBefore, Integer stockChange,
                                   Integer stockAfter, String reason, String referenceType, 
                                   Integer referenceId, String note, Integer createdBy) {
        try {
            CreateInventoryLogRequest request = CreateInventoryLogRequest.builder()
                .productVariantId(productVariantId)
                .stockBefore(stockBefore)
                .stockChange(stockChange)
                .stockAfter(stockAfter)
                .reason(reason)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .note(note)
                .createdBy(createdBy)
                .build();
            
            createInventoryLog(request);
        } catch (Exception e) {
            log.error("Failed to create inventory log", e);
            // Không throw exception để không ảnh hưởng business logic
        }
    }
    
    /**
     * Lấy inventory log theo product variant
     */
    @Transactional(readOnly = true)
    public Page<InventoryLogDTO> getInventoryLogsByProductVariant(Integer productVariantId, Pageable pageable) {
        return inventoryLogRepository.findByProductVariant_ProductVariantIdOrderByCreatedAtDesc(productVariantId, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy inventory log theo reason
     */
    @Transactional(readOnly = true)
    public Page<InventoryLogDTO> getInventoryLogsByReason(String reason, Pageable pageable) {
        return inventoryLogRepository.findByReasonOrderByCreatedAtDesc(reason, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy inventory log theo khoảng thời gian
     */
    @Transactional(readOnly = true)
    public Page<InventoryLogDTO> getInventoryLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return inventoryLogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy log gần nhất của product variant
     */
    @Transactional(readOnly = true)
    public InventoryLogDTO getLatestLogByProductVariant(Integer productVariantId) {
        InventoryLogEntity entity = inventoryLogRepository
            .findFirstByProductVariant_ProductVariantIdOrderByCreatedAtDesc(productVariantId);
        return entity != null ? convertToDTO(entity) : null;
    }
    
    /**
     * Tính tổng stock change theo product variant
     */
    @Transactional(readOnly = true)
    public Integer sumStockChangeByProductVariant(Integer productVariantId) {
        return inventoryLogRepository.sumStockChangeByProductVariantId(productVariantId);
    }
    
    /**
     * Convert Entity to DTO
     */
    private InventoryLogDTO convertToDTO(InventoryLogEntity entity) {
        return InventoryLogDTO.builder()
            .logId(entity.getLogId())
            .productVariantId(entity.getProductVariant().getProductVariantId())
            .productName(entity.getProductVariant().getProduct().getName())
            .colorName(entity.getProductVariant().getColor().getColorName())
            .sizeName(entity.getProductVariant().getSize().getSizeName())
            .stockBefore(entity.getStockBefore())
            .stockChange(entity.getStockChange())
            .stockAfter(entity.getStockAfter())
            .reason(entity.getReason())
            .referenceType(entity.getReferenceType())
            .referenceId(entity.getReferenceId())
            .note(entity.getNote())
            .createdBy(entity.getCreatedBy() != null ? entity.getCreatedBy().getUserId() : null)
            .createdByName(entity.getCreatedBy() != null ? entity.getCreatedBy().getFullName() : null)
            .createdAt(entity.getCreatedAt())
            .build();
    }
}
