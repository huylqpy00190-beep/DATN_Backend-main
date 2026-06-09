package com.java.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để tạo Inventory Log
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInventoryLogRequest {
    
    @NotNull(message = "Product Variant ID không được để trống")
    private Integer productVariantId;
    
    @NotNull(message = "Stock before không được để trống")
    private Integer stockBefore;
    
    @NotNull(message = "Stock change không được để trống")
    private Integer stockChange;
    
    @NotNull(message = "Stock after không được để trống")
    private Integer stockAfter;
    
    @NotBlank(message = "Reason không được để trống")
    private String reason; // IMPORT, ORDER, CANCEL_ORDER, RETURN_ORDER, MANUAL_ADJUST, FLASH_SALE, DAMAGED, LOST
    
    private String referenceType; // ORDER, FLASH_SALE_ORDER, MANUAL
    private Integer referenceId;
    private String note;
    private Integer createdBy;
}
