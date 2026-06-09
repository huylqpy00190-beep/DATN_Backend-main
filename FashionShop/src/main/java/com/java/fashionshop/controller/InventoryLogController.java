package com.java.fashionshop.controller;

import com.java.fashionshop.component.JwtUtil;
import com.java.fashionshop.dto.CreateInventoryLogRequest;
import com.java.fashionshop.dto.InventoryLogDTO;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.services.InventoryLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Controller cho Inventory Log
 * Chỉ Admin và Super Admin mới có quyền truy cập
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@RestController
@RequestMapping("/api/admin/inventory-logs")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class InventoryLogController {
    
    private final InventoryLogService inventoryLogService;
    private final JwtUtil jwtUtil;
    private final JpaUser userRepository;
    
    /**
     * Tạo inventory log
     * POST /api/admin/inventory-logs
     */
    @PostMapping
    public ResponseEntity<?> createInventoryLog(
            HttpServletRequest request,
            @Valid @RequestBody CreateInventoryLogRequest logRequest) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        InventoryLogDTO result = inventoryLogService.createInventoryLog(logRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Lấy inventory logs theo product variant
     * GET /api/admin/inventory-logs/product-variant/{productVariantId}?page=0&size=20
     */
    @GetMapping("/product-variant/{productVariantId}")
    public ResponseEntity<?> getInventoryLogsByProductVariant(
            HttpServletRequest request,
            @PathVariable Integer productVariantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryLogDTO> result = inventoryLogService.getInventoryLogsByProductVariant(productVariantId, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy inventory logs theo reason
     * GET /api/admin/inventory-logs/reason/{reason}?page=0&size=20
     */
    @GetMapping("/reason/{reason}")
    public ResponseEntity<?> getInventoryLogsByReason(
            HttpServletRequest request,
            @PathVariable String reason,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryLogDTO> result = inventoryLogService.getInventoryLogsByReason(reason, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy inventory logs theo khoảng thời gian
     * GET /api/admin/inventory-logs/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59&page=0&size=20
     */
    @GetMapping("/date-range")
    public ResponseEntity<?> getInventoryLogsByDateRange(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<InventoryLogDTO> result = inventoryLogService.getInventoryLogsByDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy log gần nhất của product variant
     * GET /api/admin/inventory-logs/product-variant/{productVariantId}/latest
     */
    @GetMapping("/product-variant/{productVariantId}/latest")
    public ResponseEntity<?> getLatestLogByProductVariant(
            HttpServletRequest request,
            @PathVariable Integer productVariantId) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        InventoryLogDTO result = inventoryLogService.getLatestLogByProductVariant(productVariantId);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(result);
    }
    
    /**
     * Tính tổng stock change theo product variant
     * GET /api/admin/inventory-logs/product-variant/{productVariantId}/total-change
     */
    @GetMapping("/product-variant/{productVariantId}/total-change")
    public ResponseEntity<?> sumStockChangeByProductVariant(
            HttpServletRequest request,
            @PathVariable Integer productVariantId) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Integer totalChange = inventoryLogService.sumStockChangeByProductVariant(productVariantId);
        return ResponseEntity.ok(java.util.Map.of("totalChange", totalChange != null ? totalChange : 0));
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
