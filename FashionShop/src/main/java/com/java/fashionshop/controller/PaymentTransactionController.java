package com.java.fashionshop.controller;

import com.java.fashionshop.component.JwtUtil;
import com.java.fashionshop.dto.CreatePaymentTransactionRequest;
import com.java.fashionshop.dto.PaymentTransactionDTO;
import com.java.fashionshop.dto.UpdatePaymentTransactionRequest;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.UserRole;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaUser;
import com.java.fashionshop.services.PaymentTransactionService;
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
import java.util.List;

/**
 * Controller cho Payment Transaction
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class PaymentTransactionController {
    
    private final PaymentTransactionService paymentTransactionService;
    private final JwtUtil jwtUtil;
    private final JpaUser userRepository;
    
    /**
     * Tạo payment transaction
     * POST /api/payment-transactions
     */
    @PostMapping("/payment-transactions")
    public ResponseEntity<?> createPaymentTransaction(
            HttpServletRequest request,
            @Valid @RequestBody CreatePaymentTransactionRequest transactionRequest) {
        
        UserEntity user = extractUserFromToken(request);
        
        PaymentTransactionDTO result = paymentTransactionService.createPaymentTransaction(transactionRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
    
    /**
     * Cập nhật payment transaction
     * PUT /api/payment-transactions/{transactionId}
     */
    @PutMapping("/payment-transactions/{transactionId}")
    public ResponseEntity<?> updatePaymentTransaction(
            HttpServletRequest request,
            @PathVariable Long transactionId,
            @Valid @RequestBody UpdatePaymentTransactionRequest updateRequest) {
        
        UserEntity user = extractUserFromToken(request);
        
        PaymentTransactionDTO result = paymentTransactionService.updatePaymentTransaction(transactionId, updateRequest);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Cập nhật payment transaction theo transaction code
     * PUT /api/payment-transactions/code/{transactionCode}
     */
    @PutMapping("/payment-transactions/code/{transactionCode}")
    public ResponseEntity<?> updatePaymentTransactionByCode(
            @PathVariable String transactionCode,
            @Valid @RequestBody UpdatePaymentTransactionRequest updateRequest) {
        
        PaymentTransactionDTO result = paymentTransactionService.updatePaymentTransactionByCode(transactionCode, updateRequest);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy payment transaction theo ID
     * GET /api/payment-transactions/{transactionId}
     */
    @GetMapping("/payment-transactions/{transactionId}")
    public ResponseEntity<?> getPaymentTransactionById(
            HttpServletRequest request,
            @PathVariable Long transactionId) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        PaymentTransactionDTO result = paymentTransactionService.getPaymentTransactionById(transactionId);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy payment transaction theo transaction code
     * GET /api/payment-transactions/code/{transactionCode}
     */
    @GetMapping("/payment-transactions/code/{transactionCode}")
    public ResponseEntity<?> getPaymentTransactionByCode(
            HttpServletRequest request,
            @PathVariable String transactionCode) {
        
        UserEntity user = extractUserFromToken(request);
        
        PaymentTransactionDTO result = paymentTransactionService.getPaymentTransactionByCode(transactionCode);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy tất cả payment transactions của order
     * GET /api/orders/{orderId}/payment-transactions
     */
    @GetMapping("/orders/{orderId}/payment-transactions")
    public ResponseEntity<?> getPaymentTransactionsByOrder(
            HttpServletRequest request,
            @PathVariable Integer orderId) {
        
        UserEntity user = extractUserFromToken(request);
        
        List<PaymentTransactionDTO> result = paymentTransactionService.getPaymentTransactionsByOrder(orderId);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy payment transactions theo gateway (Admin only)
     * GET /api/admin/payment-transactions/gateway/{gateway}?page=0&size=20
     */
    @GetMapping("/admin/payment-transactions/gateway/{gateway}")
    public ResponseEntity<?> getPaymentTransactionsByGateway(
            HttpServletRequest request,
            @PathVariable String gateway,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentTransactionDTO> result = paymentTransactionService.getPaymentTransactionsByGateway(gateway, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy payment transactions theo status (Admin only)
     * GET /api/admin/payment-transactions/status/{status}?page=0&size=20
     */
    @GetMapping("/admin/payment-transactions/status/{status}")
    public ResponseEntity<?> getPaymentTransactionsByStatus(
            HttpServletRequest request,
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentTransactionDTO> result = paymentTransactionService.getPaymentTransactionsByStatus(status, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Lấy payment transactions theo khoảng thời gian (Admin only)
     * GET /api/admin/payment-transactions/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59&page=0&size=20
     */
    @GetMapping("/admin/payment-transactions/date-range")
    public ResponseEntity<?> getPaymentTransactionsByDateRange(
            HttpServletRequest request,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentTransactionDTO> result = paymentTransactionService.getPaymentTransactionsByDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(result);
    }
    
    /**
     * Thống kê payment transactions (Admin only)
     * GET /api/admin/payment-transactions/stats
     */
    @GetMapping("/admin/payment-transactions/stats")
    public ResponseEntity<?> getPaymentTransactionStats(HttpServletRequest request) {
        UserEntity user = extractUserFromToken(request);
        checkAdminPermission(user);
        
        return ResponseEntity.ok(java.util.Map.of(
            "totalPending", paymentTransactionService.countByStatus("PENDING"),
            "totalSuccess", paymentTransactionService.countByStatus("SUCCESS"),
            "totalFailed", paymentTransactionService.countByStatus("FAILED"),
            "totalRefunded", paymentTransactionService.countByStatus("REFUNDED"),
            "totalVNPay", paymentTransactionService.countByGateway("VNPAY"),
            "totalMomo", paymentTransactionService.countByGateway("MOMO"),
            "totalCOD", paymentTransactionService.countByGateway("COD")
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
