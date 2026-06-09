package com.java.fashionshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity cho bảng order_return_media
 * Lưu ảnh/video yêu cầu trả hàng (chuẩn hóa từ JSON)
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Entity
@Table(name = "order_return_media", indexes = {
    @Index(name = "IX_OrderReturnMedia_Return", columnList = "return_id, uploaded_at"),
    @Index(name = "IX_OrderReturnMedia_Type", columnList = "media_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderReturnMediaEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "media_id")
    private Integer mediaId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id", nullable = false)
    private OrderReturnEntity returnRequest;
    
    @Column(name = "media_url", nullable = false, length = 500)
    private String mediaUrl;
    
    @Column(name = "media_type", nullable = false, length = 20)
    private String mediaType; // IMAGE, VIDEO
    
    @Column(name = "file_size")
    private Long fileSize; // Kích thước file (bytes)
    
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;
    
    @PrePersist
    protected void onCreate() {
        if (uploadedAt == null) {
            uploadedAt = LocalDateTime.now();
        }
    }
}
