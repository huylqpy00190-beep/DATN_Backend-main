package com.java.fashionshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity cho bảng notifications
 * Thông báo cho người dùng
 * Maps to: notifications table in FashionShop_3NF database
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "IX_Notifications_User", columnList = "user_id, is_read")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @Column(name = "notification_type", nullable = false, length = 50)
    private String notificationType; // ORDER, FLASH_SALE, VOUCHER, SYSTEM, PROMOTION, REVIEW
    
    @Column(name = "title", nullable = false, length = 255)
    private String title;
    
    @Column(name = "content", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String content;
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (isRead == null) {
            isRead = false;
        }
    }
    
    /**
     * Đánh dấu thông báo đã đọc
     */
    public void markAsRead() {
        this.isRead = true;
    }
}
