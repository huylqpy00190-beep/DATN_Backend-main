package com.java.fashionshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO để tạo Order Return Media
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderReturnMediaRequest {
    
    @NotNull(message = "Return ID không được để trống")
    private Integer returnId;
    
    @NotBlank(message = "Media URL không được để trống")
    private String mediaUrl;
    
    @NotBlank(message = "Media type không được để trống")
    private String mediaType; // IMAGE, VIDEO
    
    private Long fileSize;
}
