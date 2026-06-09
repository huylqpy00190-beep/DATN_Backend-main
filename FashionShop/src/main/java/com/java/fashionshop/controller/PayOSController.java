package com.java.fashionshop.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import com.java.fashionshop.dto.PayOSPaymentRequest;
import com.java.fashionshop.dto.PayOSPaymentResponse;
import com.java.fashionshop.services.PayOSService;

import lombok.extern.slf4j.Slf4j;

/**
 * PayOS Payment Controller
 * Xử lý các request liên quan đến thanh toán PayOS
 */
@RestController
@RequestMapping("/api/payment/payos")
@Slf4j
public class PayOSController {

    @Autowired
    private PayOSService payOSService;

    /**
     * Tạo payment link
     * POST /api/payment/payos/create
     */
    @PostMapping("/create")
    public ResponseEntity<?> createPaymentLink(@RequestBody PayOSPaymentRequest request) {
        try {
            log.info("Creating PayOS payment link for order: {}", request.getOrderId());
            
            PayOSPaymentResponse response = payOSService.createPaymentLink(request);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error creating payment link: ", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Webhook nhận thông báo từ PayOS
     * POST /api/payment/payos/webhook
     */
    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestBody Map<String, Object> webhookData) {
        try {
            log.info("Received PayOS webhook");
            
            // Xác minh webhook
            boolean isValid = payOSService.verifyWebhookData(webhookData);
            
            if (!isValid) {
                log.warn("Invalid webhook signature");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
            }

            // Parse webhook data và xử lý
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) webhookData.get("data");
            if (data != null) {
                String orderCode = String.valueOf(data.get("orderCode"));
                String status = (String) data.get("status");
                
                if ("PAID".equals(status)) {
                    payOSService.handlePaymentSuccess(orderCode);
                } else if ("CANCELLED".equals(status)) {
                    payOSService.handlePaymentFailure(orderCode);
                }
            }
            
            return ResponseEntity.ok("Webhook processed");
            
        } catch (Exception e) {
            log.error("Error handling webhook: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * Update payment status manually
     * POST /api/payment/payos/update-status/{orderCode}
     */
    @PostMapping("/update-status/{orderCode}")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable String orderCode) {
        try {
            log.info("Updating payment status for orderCode: {}", orderCode);
            
            payOSService.handlePaymentSuccess(orderCode);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Payment status updated successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error updating payment status: ", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Return URL - Xử lý khi thanh toán thành công
     * GET /api/payment/payos/return
     */
    @GetMapping("/return")
    public RedirectView handleReturn(
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) String status) {
        
        try {
            log.info("Payment return callback - orderCode: {}, status: {}", orderCode, status);
            
            // Update payment status khi PayOS redirect về
            if (orderCode != null) {
                payOSService.handlePaymentSuccess(orderCode);
                // Chuyển hướng về trang thành công ở frontend
                return new RedirectView("http://localhost:5173/payment/success?orderCode=" + orderCode);
            } else {
                // Chuyển hướng về trang thất bại
                return new RedirectView("http://localhost:5173/payment/failed?orderCode=" + orderCode);
            }
            
        } catch (Exception e) {
            log.error("Error handling return: ", e);
            return new RedirectView("http://localhost:5173/payment/error");
        }
    }

    /**
     * Cancel URL - Xử lý khi user hủy thanh toán
     * GET /api/payment/payos/cancel
     */
    @GetMapping("/cancel")
    public RedirectView handleCancel(@RequestParam(required = false) String orderCode) {
        try {
            log.info("Payment cancelled - orderCode: {}", orderCode);
            
            if (orderCode != null) {
                payOSService.handlePaymentFailure(orderCode);
            }
            
            // Chuyển hướng về trang đã hủy ở frontend
            return new RedirectView("http://localhost:5173/payment/cancelled?orderCode=" + orderCode);
            
        } catch (Exception e) {
            log.error("Error handling cancel: ", e);
            return new RedirectView("http://localhost:5173/payment/error");
        }
    }

    /**
     * Lấy thông tin payment
     * GET /api/payment/payos/info/{orderCode}
     */
    @GetMapping("/info/{orderCode}")
    public ResponseEntity<?> getPaymentInfo(@PathVariable Long orderCode) {
        try {
            log.info("Getting payment info for orderCode: {}", orderCode);
            
            var paymentInfo = payOSService.getPaymentInfo(orderCode);
            
            return ResponseEntity.ok(paymentInfo);
            
        } catch (Exception e) {
            log.error("Error getting payment info: ", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Hủy payment link
     * POST /api/payment/payos/cancel/{orderCode}
     */
    @PostMapping("/cancel/{orderCode}")
    public ResponseEntity<?> cancelPaymentLink(
            @PathVariable Long orderCode,
            @RequestParam(required = false, defaultValue = "User cancelled") String reason) {
        
        try {
            log.info("Cancelling payment link - orderCode: {}", orderCode);
            
            payOSService.cancelPaymentLink(orderCode, reason);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Payment link cancelled successfully");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error cancelling payment link: ", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
