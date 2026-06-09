package com.java.fashionshop.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO cho OrderReturnMedia
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderReturnMediaDTO {
    private Integer mediaId;
    private Integer returnId;
    private String mediaUrl;
    private String mediaType;
    private Long fileSize;
    private LocalDateTime uploadedAt;
}
