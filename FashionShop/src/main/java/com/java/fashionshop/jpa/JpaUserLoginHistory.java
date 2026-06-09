package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.UserLoginHistoryEntity;
import com.java.fashionshop.enums.LoginStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA Repository for UserLoginHistoryEntity
 * Maps to user_login_history table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaUserLoginHistory extends JpaRepository<UserLoginHistoryEntity, Long> {
    
    /**
     * Tìm lịch sử login của user
     */
    Page<UserLoginHistoryEntity> findByUser_UserIdOrderByCreatedAtDesc(Integer userId, Pageable pageable);
    
    /**
     * Tìm lịch sử login theo status
     */
    List<UserLoginHistoryEntity> findByUser_UserIdAndLoginStatusOrderByCreatedAtDesc(
        Integer userId, 
        LoginStatus loginStatus
    );
    
    /**
     * Đếm số lần login failed gần đây
     */
    @Query("SELECT COUNT(h) FROM UserLoginHistoryEntity h " +
           "WHERE h.user.userId = :userId " +
           "AND h.loginStatus = :status " +
           "AND h.createdAt >= :since")
    long countFailedLoginsSince(Integer userId, LoginStatus status, LocalDateTime since);
    
    /**
     * Tìm login cuối cùng thành công
     */
    @Query("SELECT h FROM UserLoginHistoryEntity h " +
           "WHERE h.user.userId = :userId " +
           "AND h.loginStatus = 'SUCCESS' " +
           "ORDER BY h.createdAt DESC")
    List<UserLoginHistoryEntity> findLastSuccessfulLogin(Integer userId, Pageable pageable);
}
