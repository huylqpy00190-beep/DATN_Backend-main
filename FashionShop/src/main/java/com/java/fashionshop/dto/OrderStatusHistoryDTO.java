package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for OrderStatusHistoryEntity
 * Order status change audit trail
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusHistoryDTO {
    private Integer historyId;
    private Integer orderId;
    private String oldStatus;
    private String newStatus;
    private String note;
    private Integer updatedBy;
    private String updatedByName;
    private LocalDateTime createdAt;
}
