package com.java.fashionshop.repository;

import com.java.fashionshop.entity.UserSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for UserSessionEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSessionEntity, Long> {
    
    /**
     * Tìm session theo token hash
     */
    Optional<UserSessionEntity> findByTokenHash(String tokenHash);
    
    /**
     * Tìm session active theo token hash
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
     * Xóa các session đã hết hạn
     */
    @Modifying
    @Query("DELETE FROM UserSessionEntity s WHERE s.expiresAt < :now")
    void deleteExpiredSessions(LocalDateTime now);
    
    /**
     * Vô hiệu hóa session theo token hash
     */
    @Modifying
    @Query("UPDATE UserSessionEntity s SET s.isActive = false WHERE s.tokenHash = :tokenHash")
    void deactivateByTokenHash(String tokenHash);
}
