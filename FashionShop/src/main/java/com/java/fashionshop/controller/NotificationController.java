package com.java.fashionshop.controller;

import com.java.fashionshop.component.JwtUtil;
import com.java.fashionshop.dto.CreateNotificationRequest;
import com.java.fashionshop.dto.NotificationDTO;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.services.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller cho Notification
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;
    private final JpaUser userRepository;
    
    /**
     * Tạo notification (Admin only)
     * POST /api/admin/notifications
     */
    @PostMapping("/admin/notifications")
    public ResponseEntity<?> createNotification(
            HttpServletRequest request,
            @Valid @RequestBody CreateNotificationRequest notificationRequest) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        NotificationDTO result = notificationService.createNotification(notificationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Lấy tất cả notifications của user hiện tại
     * GET /api/user/notifications?page=0&size=20
     */
    @GetMapping("/user/notifications")
    public ResponseEntity<?> getMyNotifications(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> result = notificationService.getNotificationsByUser(user.getUserId(), pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy notifications chưa đọc của user hiện tại
     * GET /api/user/notifications/unread?page=0&size=20
     */
    @GetMapping("/user/notifications/unread")
    public ResponseEntity<?> getMyUnreadNotifications(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> result = notificationService.getUnreadNotificationsByUser(user.getUserId(), pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy notifications theo type
     * GET /api/user/notifications/type/{type}?page=0&size=20
     */
    @GetMapping("/user/notifications/type/{type}")
    public ResponseEntity<?> getMyNotificationsByType(
            HttpServletRequest request,
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> result = notificationService.getNotificationsByType(user.getUserId(), type, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Đếm số notifications chưa đọc
     * GET /api/user/notifications/unread/count
     */
    @GetMapping("/user/notifications/unread/count")
    public ResponseEntity<?> countUnreadNotifications(HttpServletRequest request) {
        UserEntity user = extractUserFromToken(request);
        
        Long count = notificationService.countUnreadNotifications(user.getUserId());
        return ResponseEntity.ok(java.util.Map.of("count", count));
    }
    
    /**
     * Đánh dấu notification là đã đọc
     * PUT /api/user/notifications/{notificationId}/read
     */
    @PutMapping("/user/notifications/{notificationId}/read")
    public ResponseEntity<?> markAsRead(
            HttpServletRequest request,
            @PathVariable Long notificationId) {
        
        UserEntity user = extractUserFromToken(request);
        
        NotificationDTO result = notificationService.markAsRead(notificationId, user.getUserId());
        return ResponseEntity.ok(result);
    }
    
    /**
     * Đánh dấu tất cả notifications là đã đọc
     * PUT /api/user/notifications/read-all
     */
    @PutMapping("/user/notifications/read-all")
    public ResponseEntity<?> markAllAsRead(HttpServletRequest request) {
        UserEntity user = extractUserFromToken(request);
        
        int count = notificationService.markAllAsRead(user.getUserId());
        return ResponseEntity.ok(java.util.Map.of(
            "message", "Đã đánh dấu tất cả thông báo là đã đọc",
            "count", count
        ));
    }
    
    /**
     * Xóa notification
     * DELETE /api/user/notifications/{notificationId}
     */
    @DeleteMapping("/user/notifications/{notificationId}")
    public ResponseEntity<?> deleteNotification(
            HttpServletRequest request,
            @PathVariable Long notificationId) {
        
        UserEntity user = extractUserFromToken(request);
        
        notificationService.deleteNotification(notificationId, user.getUserId());
        return ResponseEntity.ok(java.util.Map.of("message", "Đã xóa thông báo thành công"));
    }
    
    /**
     * Xóa notifications cũ hơn X ngày (Admin only)
     * DELETE /api/admin/notifications/old?days=30
     */
    @DeleteMapping("/admin/notifications/old")
    public ResponseEntity<?> deleteOldNotifications(
            HttpServletRequest request,
            @RequestParam(defaultValue = "30") int days) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        int count = notificationService.deleteOldNotifications(days);
        return ResponseEntity.ok(java.util.Map.of(
            "message", "Đã xóa thông báo cũ thành công",
            "count", count
        ));
    }
    
    /**
     * Extract user from JWT token
     */
    private UserEntity extractUserFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw ApiException.unauthorized("Token không hợp lệ");
        }
        
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email)
            .orElseThrow(() -> ApiException.unauthorized("User không tồn tại"));
    }
    
    /**
     * Kiểm tra quyền Admin hoặc Super Admin
     */
    private void checkAdminPermission(UserEntity user) {
        if (user.getRole() != UserRole.ADMIN && user.getRole() != UserRole.SUPER_ADMIN) {
            throw ApiException.forbidden("Chỉ Admin và Super Admin mới có quyền truy cập");
        }
    }
}
