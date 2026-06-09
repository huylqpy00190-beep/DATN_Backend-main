package com.java.fashionshop.repository;

import com.java.fashionshop.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository cho NotificationEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    
    /**
     * Tìm tất cả notification của user
     */
    Page<NotificationEntity> findByUser_UserIdOrderByCreatedAtDesc(Integer userId, Pageable pageable);
    
    /**
     * Tìm notification chưa đọc của user
     */
    Page<NotificationEntity> findByUser_UserIdAndIsReadOrderByCreatedAtDesc(
        Integer userId,
        Boolean isRead,
        Pageable pageable
    );
    
    /**
     * Tìm notification theo notification type
     */
    Page<NotificationEntity> findByUser_UserIdAndNotificationTypeOrderByCreatedAtDesc(
        Integer userId,
        String notificationType,
        Pageable pageable
    );
    
    /**
     * Đếm số notification chưa đọc
     */
    Long countByUser_UserIdAndIsRead(Integer userId, Boolean isRead);
    
    /**
     * Đánh dấu tất cả notification của user là đã đọc
     */
    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true " +
           "WHERE n.user.userId = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") Integer userId, @Param("readAt") LocalDateTime readAt);
    
    /**
     * Đánh dấu notification là đã đọc
     */
    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true " +
           "WHERE n.notificationId = :notificationId")
    int markAsRead(@Param("notificationId") Long notificationId, @Param("readAt") LocalDateTime readAt);
    
    /**
     * Xóa notification cũ hơn X ngày
     */
    @Modifying
    @Query("DELETE FROM NotificationEntity n WHERE n.createdAt < :date")
    int deleteOlderThan(@Param("date") LocalDateTime date);
    
    /**
     * Tìm notification theo khoảng thời gian
     */
    Page<NotificationEntity> findByUser_UserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
        Integer userId,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Pageable pageable
    );
}
