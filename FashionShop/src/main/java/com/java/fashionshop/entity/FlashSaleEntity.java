package com.java.fashionshop.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.java.fashionshop.enums.FlashSaleStatus;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "flash_sales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "flash_sale_id")
    private Integer flashSaleId;
    
    @Column(name = "flash_sale_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String flashSaleName;
    
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FlashSaleStatus status = FlashSaleStatus.UPCOMING;
    
    @Column(name = "banner_image", length = 500)
    private String bannerImage;
    
    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private UserEntity createdBy;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private UserEntity updatedBy;
    
    @OneToMany(mappedBy = "flashSale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FlashSaleProductEntity> products;
    
    @OneToMany(mappedBy = "flashSale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FlashSaleOrderEntity> orders;
    
    // Helper methods
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return isEnabled && 
               status == FlashSaleStatus.ACTIVE && 
               now.isAfter(startTime) && 
               now.isBefore(endTime);
    }
    
    public boolean isUpcoming() {
        return status == FlashSaleStatus.UPCOMING && 
               LocalDateTime.now().isBefore(startTime);
    }
    
    public boolean isEnded() {
        return status == FlashSaleStatus.ENDED || 
               LocalDateTime.now().isAfter(endTime);
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        updateStatus();
    }
    
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
        updateStatus();
    }
    
    private void updateStatus() {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime)) {
            this.status = FlashSaleStatus.UPCOMING;
        } else if (now.isAfter(endTime)) {
            this.status = FlashSaleStatus.ENDED;
        } else if (now.isAfter(startTime) && now.isBefore(endTime)) {
            if (this.status != FlashSaleStatus.SOLD_OUT && this.status != FlashSaleStatus.CANCELLED) {
                this.status = FlashSaleStatus.ACTIVE;
            }
        }
    }
    
    // DEPRECATED: For backward compatibility
    @Deprecated
    public String getName() {
        return this.flashSaleName;
    }
    
    @Deprecated
    public void setName(String name) {
        this.flashSaleName = name;
    }
}
