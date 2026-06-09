package com.java.fashionshop.services;

import com.java.fashionshop.dto.CreateNotificationRequest;
import com.java.fashionshop.dto.NotificationDTO;
import com.java.fashionshop.entity.NotificationEntity;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service cho Notification
 * Quản lý thông báo cho người dùng
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final JpaUser userRepository;
    
    /**
     * Tạo notification
     */
    @Transactional
    public NotificationDTO createNotification(CreateNotificationRequest request) {
        UserEntity user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> ApiException.notFound("User không tồn tại"));
        
        NotificationEntity entity = NotificationEntity.builder()
            .user(user)
            .notificationType(request.getType())
            .title(request.getTitle())
            .content(request.getContent())
            .build();
        
        NotificationEntity saved = notificationRepository.save(entity);
        log.info("Created notification for user {}: {}", request.getUserId(), request.getTitle());
        
        return convertToDTO(saved);
    }
    
    /**
     * Tạo notification (helper method)
     */
    @Transactional
    public void sendNotification(Integer userId, String type, String title, String content) {
        try {
            CreateNotificationRequest request = CreateNotificationRequest.builder()
                .userId(userId)
                .type(type)
                .title(title)
                .content(content)
                .build();
            
            createNotification(request);
        } catch (Exception e) {
            log.error("Failed to send notification", e);
            // Không throw exception để không ảnh hưởng business logic
        }
    }
    
    /**
     * Lấy tất cả notification của user
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getNotificationsByUser(Integer userId, Pageable pageable) {
        return notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy notification chưa đọc của user
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getUnreadNotificationsByUser(Integer userId, Pageable pageable) {
        return notificationRepository.findByUser_UserIdAndIsReadOrderByCreatedAtDesc(userId, false, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy notification theo type
     */
    @Transactional(readOnly = true)
    public Page<NotificationDTO> getNotificationsByType(Integer userId, String type, Pageable pageable) {
        return notificationRepository.findByUser_UserIdAndNotificationTypeOrderByCreatedAtDesc(userId, type, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Đếm số notification chưa đọc
     */
    @Transactional(readOnly = true)
    public Long countUnreadNotifications(Integer userId) {
        return notificationRepository.countByUser_UserIdAndIsRead(userId, false);
    }
    
    /**
     * Đánh dấu notification là đã đọc
     */
    @Transactional
    public NotificationDTO markAsRead(Long notificationId, Integer userId) {
        NotificationEntity entity = notificationRepository.findById(notificationId)
            .orElseThrow(() -> ApiException.notFound("Notification không tồn tại"));
        
        // Kiểm tra notification thuộc về user
        if (!entity.getUser().getUserId().equals(userId)) {
            throw ApiException.forbidden("Không có quyền truy cập notification này");
        }
        
        entity.markAsRead();
        NotificationEntity saved = notificationRepository.save(entity);
        log.info("Marked notification {} as read", notificationId);
        
        return convertToDTO(saved);
    }
    
    /**
     * Đánh dấu tất cả notification của user là đã đọc
     */
    @Transactional
    public int markAllAsRead(Integer userId) {
        int count = notificationRepository.markAllAsReadByUserId(userId, LocalDateTime.now());
        log.info("Marked {} notifications as read for user {}", count, userId);
        return count;
    }
    
    /**
     * Xóa notification
     */
    @Transactional
    public void deleteNotification(Long notificationId, Integer userId) {
        NotificationEntity entity = notificationRepository.findById(notificationId)
            .orElseThrow(() -> ApiException.notFound("Notification không tồn tại"));
        
        // Kiểm tra notification thuộc về user
        if (!entity.getUser().getUserId().equals(userId)) {
            throw ApiException.forbidden("Không có quyền xóa notification này");
        }
        
        notificationRepository.delete(entity);
        log.info("Deleted notification {}", notificationId);
    }
    
    /**
     * Xóa notification cũ hơn X ngày
     */
    @Transactional
    public int deleteOldNotifications(int days) {
        LocalDateTime date = LocalDateTime.now().minusDays(days);
        int count = notificationRepository.deleteOlderThan(date);
        log.info("Deleted {} old notifications", count);
        return count;
    }
    
    /**
     * Convert Entity to DTO
     */
    private NotificationDTO convertToDTO(NotificationEntity entity) {
        return NotificationDTO.builder()
            .notificationId(entity.getNotificationId())
            .userId(entity.getUser().getUserId())
            .type(entity.getNotificationType())
            .title(entity.getTitle())
            .content(entity.getContent())
            .isRead(entity.getIsRead())
            .createdAt(entity.getCreatedAt())
            .build();
    }
}
