package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.UserSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for UserSessionEntity
 * Maps to user_sessions table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaUserSession extends JpaRepository<UserSessionEntity, Long> {
    
    /**
     * Tìm session theo token hash
     */
    Optional<UserSessionEntity> findByTokenHash(String tokenHash);
    
    /**
     * Tìm session active theo token
     */
    Optional<UserSessionEntity> findByTokenHashAndIsActiveTrue(String tokenHash);
    
    /**
     * Tìm tất cả session active của user
     */
    List<UserSessionEntity> findByUser_UserIdAndIsActiveTrueOrderByCreatedAtDesc(Integer userId);
    
    /**
     * Vô hiệu hóa tất cả session của user
     */
    @Modifying
    @Query("UPDATE UserSessionEntity s SET s.isActive = false WHERE s.user.userId = :userId")
    void deactivateAllSessionsByUserId(Integer userId);
    
    /**
     * Xóa session đã hết hạn
     */
    @Modifying
    @Query("DELETE FROM UserSessionEntity s WHERE s.expiresAt < :now")
    void deleteExpiredSessions(LocalDateTime now);
}
