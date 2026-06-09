package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO cho InventoryLog
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryLogDTO {
    private Long logId;
    private Integer productVariantId;
    private String productName;
    private String colorName;
    private String sizeName;
    private Integer stockBefore;
    private Integer stockChange;
    private Integer stockAfter;
    private String reason;
    private String referenceType;
    private Integer referenceId;
    private String note;
    private Integer createdBy;
    private String createdByName;
    private LocalDateTime createdAt;
}
