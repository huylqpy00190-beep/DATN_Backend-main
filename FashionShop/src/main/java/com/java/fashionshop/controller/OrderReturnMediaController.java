package com.java.fashionshop.controller;

import com.java.fashionshop.component.JwtUtil;
import com.java.fashionshop.dto.CreateOrderReturnMediaRequest;
import com.java.fashionshop.dto.OrderReturnMediaDTO;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.services.OrderReturnMediaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller cho Order Return Media
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class OrderReturnMediaController {
    
    private final OrderReturnMediaService orderReturnMediaService;
    private final JwtUtil jwtUtil;
    private final JpaUser userRepository;
    
    /**
     * Tạo order return media
     * POST /api/order-return-media
     */
    @PostMapping("/order-return-media")
    public ResponseEntity<?> createOrderReturnMedia(
            HttpServletRequest request,
            @Valid @RequestBody CreateOrderReturnMediaRequest mediaRequest) {
        
        UserEntity user = extractUserFromToken(request);
        
        OrderReturnMediaDTO result = orderReturnMediaService.createOrderReturnMedia(mediaRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Tạo nhiều order return media
     * POST /api/order-return-media/batch
     */
    @PostMapping("/order-return-media/batch")
    public ResponseEntity<?> createMultipleOrderReturnMedia(
            HttpServletRequest request,
            @Valid @RequestBody List<CreateOrderReturnMediaRequest> mediaRequests) {
        
        UserEntity user = extractUserFromToken(request);
        
        List<OrderReturnMediaDTO> result = orderReturnMediaService.createMultipleOrderReturnMedia(mediaRequests);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Lấy tất cả media của return request
     * GET /api/order-returns/{returnId}/media
     */
    @GetMapping("/order-returns/{returnId}/media")
    public ResponseEntity<?> getMediaByReturnRequest(
            HttpServletRequest request,
            @PathVariable Integer returnId) {
        
        UserEntity user = extractUserFromToken(request);
        
        List<OrderReturnMediaDTO> result = orderReturnMediaService.getMediaByReturnRequest(returnId);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy media theo type
     * GET /api/order-returns/{returnId}/media/type/{mediaType}
     */
    @GetMapping("/order-returns/{returnId}/media/type/{mediaType}")
    public ResponseEntity<?> getMediaByReturnRequestAndType(
            HttpServletRequest request,
            @PathVariable Integer returnId,
            @PathVariable String mediaType) {
        
        UserEntity user = extractUserFromToken(request);
        
        List<OrderReturnMediaDTO> result = orderReturnMediaService.getMediaByReturnRequestAndType(returnId, mediaType);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Đếm số lượng media
     * GET /api/order-returns/{returnId}/media/count
     */
    @GetMapping("/order-returns/{returnId}/media/count")
    public ResponseEntity<?> countMediaByReturnRequest(
            HttpServletRequest request,
            @PathVariable Integer returnId) {
        
        UserEntity user = extractUserFromToken(request);
        
        Long count = orderReturnMediaService.countMediaByReturnRequest(returnId);
        return ResponseEntity.ok(java.util.Map.of("count", count));
    }
    
    /**
     * Tính tổng kích thước file
     * GET /api/order-returns/{returnId}/media/total-size
     */
    @GetMapping("/order-returns/{returnId}/media/total-size")
    public ResponseEntity<?> sumFileSizeByReturnRequest(
            HttpServletRequest request,
            @PathVariable Integer returnId) {
        
        UserEntity user = extractUserFromToken(request);
        
        Long totalSize = orderReturnMediaService.sumFileSizeByReturnRequest(returnId);
        return ResponseEntity.ok(java.util.Map.of("totalSize", totalSize != null ? totalSize : 0));
    }
    
    /**
     * Xóa media (Admin only)
     * DELETE /api/admin/order-return-media/{mediaId}
     */
    @DeleteMapping("/admin/order-return-media/{mediaId}")
    public ResponseEntity<?> deleteMedia(
            HttpServletRequest request,
            @PathVariable Integer mediaId) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        orderReturnMediaService.deleteMedia(mediaId);
        return ResponseEntity.ok(java.util.Map.of("message", "Đã xóa media thành công"));
    }
    
    /**
     * Xóa tất cả media của return request (Admin only)
     * DELETE /api/admin/order-returns/{returnId}/media
     */
    @DeleteMapping("/admin/order-returns/{returnId}/media")
    public ResponseEntity<?> deleteAllMediaByReturnRequest(
            HttpServletRequest request,
            @PathVariable Integer returnId) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        orderReturnMediaService.deleteAllMediaByReturnRequest(returnId);
        return ResponseEntity.ok(java.util.Map.of("message", "Đã xóa tất cả media thành công"));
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
