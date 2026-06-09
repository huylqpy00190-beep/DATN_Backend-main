package com.java.fashionshop.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.java.fashionshop.enums.FlashSaleStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleDTO {
    private Integer flashSaleId;
    private String name;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private FlashSaleStatus status;
    private String bannerImage;
    private Boolean isEnabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer createdBy;
    private String createdByName;
    private Integer updatedBy;
    private String updatedByName;
    private List<FlashSaleProductDTO> products;
    private Integer totalProducts;
    private Integer totalSold;
    private Integer productCount;
    private Integer totalSoldQuantity;
    private Long timeRemaining; // seconds
    private Boolean isActive;
    private Boolean isUpcoming;
    private Boolean isEnded;
}
