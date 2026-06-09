package com.java.fashionshop.services;

import com.java.fashionshop.dto.CreatePaymentTransactionRequest;
import com.java.fashionshop.dto.PaymentTransactionDTO;
import com.java.fashionshop.dto.UpdatePaymentTransactionRequest;
import com.java.fashionshop.entity.OrderEntity;
import com.java.fashionshop.entity.PaymentTransactionEntity;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaOrder;
import com.java.fashionshop.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service cho Payment Transaction
 * Quản lý giao dịch thanh toán từ các gateway
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentTransactionService {
    
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final JpaOrder orderRepository;
    
    /**
     * Tạo payment transaction
     */
    @Transactional
    public PaymentTransactionDTO createPaymentTransaction(CreatePaymentTransactionRequest request) {
        // Kiểm tra order tồn tại
        OrderEntity order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> ApiException.notFound("Order không tồn tại"));
        
        // Kiểm tra transaction number đã tồn tại chưa
        if (paymentTransactionRepository.existsByTransactionNumber(request.getTransactionCode())) {
            throw ApiException.conflict("Transaction number đã tồn tại");
        }
        
        PaymentTransactionEntity entity = PaymentTransactionEntity.builder()
            .order(order)
            .transactionNumber(request.getTransactionCode())
            .paymentMethod(request.getGateway())
            .amount(request.getAmount())
            .status(request.getStatus() != null ? request.getStatus() : "PENDING")
            .build();
        
        PaymentTransactionEntity saved = paymentTransactionRepository.save(entity);
        log.info("Created payment transaction: {} - {} - {}", 
            request.getTransactionCode(), request.getGateway(), request.getAmount());
        
        return convertToDTO(saved);
    }
    
    /**
     * Cập nhật payment transaction
     */
    @Transactional
    public PaymentTransactionDTO updatePaymentTransaction(Long transactionId, UpdatePaymentTransactionRequest request) {
        PaymentTransactionEntity entity = paymentTransactionRepository.findById(transactionId)
            .orElseThrow(() -> ApiException.notFound("Payment transaction không tồn tại"));
        
        entity.setStatus(request.getStatus());
        
        PaymentTransactionEntity saved = paymentTransactionRepository.save(entity);
        log.info("Updated payment transaction: {} - {}", transactionId, request.getStatus());
        
        return convertToDTO(saved);
    }
    
    /**
     * Cập nhật payment transaction theo transaction number
     */
    @Transactional
    public PaymentTransactionDTO updatePaymentTransactionByCode(String transactionNumber, UpdatePaymentTransactionRequest request) {
        PaymentTransactionEntity entity = paymentTransactionRepository.findByTransactionNumber(transactionNumber)
            .orElseThrow(() -> ApiException.notFound("Payment transaction không tồn tại"));
        
        entity.setStatus(request.getStatus());
        
        PaymentTransactionEntity saved = paymentTransactionRepository.save(entity);
        log.info("Updated payment transaction by code: {} - {}", transactionNumber, request.getStatus());
        
        return convertToDTO(saved);
    }
    
    /**
     * Lấy payment transaction theo ID
     */
    @Transactional(readOnly = true)
    public PaymentTransactionDTO getPaymentTransactionById(Long transactionId) {
        PaymentTransactionEntity entity = paymentTransactionRepository.findById(transactionId)
            .orElseThrow(() -> ApiException.notFound("Payment transaction không tồn tại"));
        return convertToDTO(entity);
    }
    
    /**
     * Lấy payment transaction theo transaction number
     */
    @Transactional(readOnly = true)
    public PaymentTransactionDTO getPaymentTransactionByCode(String transactionNumber) {
        PaymentTransactionEntity entity = paymentTransactionRepository.findByTransactionNumber(transactionNumber)
            .orElseThrow(() -> ApiException.notFound("Payment transaction không tồn tại"));
        return convertToDTO(entity);
    }
    
    /**
     * Lấy tất cả payment transaction của order
     */
    @Transactional(readOnly = true)
    public List<PaymentTransactionDTO> getPaymentTransactionsByOrder(Integer orderId) {
        return paymentTransactionRepository.findByOrder_OrderIdOrderByCreatedAtDesc(orderId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy payment transaction theo payment method
     */
    @Transactional(readOnly = true)
    public Page<PaymentTransactionDTO> getPaymentTransactionsByGateway(String paymentMethod, Pageable pageable) {
        return paymentTransactionRepository.findByPaymentMethodOrderByCreatedAtDesc(paymentMethod, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy payment transaction theo status
     */
    @Transactional(readOnly = true)
    public Page<PaymentTransactionDTO> getPaymentTransactionsByStatus(String status, Pageable pageable) {
        return paymentTransactionRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Lấy payment transaction theo khoảng thời gian
     */
    @Transactional(readOnly = true)
    public Page<PaymentTransactionDTO> getPaymentTransactionsByDateRange(LocalDateTime startDate, 
                                                                         LocalDateTime endDate, 
                                                                         Pageable pageable) {
        return paymentTransactionRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate, pageable)
            .map(this::convertToDTO);
    }
    
    /**
     * Đếm số lượng transaction theo status
     */
    @Transactional(readOnly = true)
    public Long countByStatus(String status) {
        return paymentTransactionRepository.countByStatus(status);
    }
    
    /**
     * Đếm số lượng transaction theo payment method
     */
    @Transactional(readOnly = true)
    public Long countByGateway(String paymentMethod) {
        return paymentTransactionRepository.countByPaymentMethod(paymentMethod);
    }
    
    /**
     * Tính tổng tiền theo payment method và status
     */
    @Transactional(readOnly = true)
    public Double sumAmountByGatewayAndStatus(String paymentMethod, String status) {
        return paymentTransactionRepository.sumAmountByPaymentMethodAndStatus(paymentMethod, status);
    }
    
    /**
     * Convert Entity to DTO
     */
    private PaymentTransactionDTO convertToDTO(PaymentTransactionEntity entity) {
        return PaymentTransactionDTO.builder()
            .transactionId(entity.getTransactionId())
            .orderId(entity.getOrder().getOrderId())
            .transactionCode(entity.getTransactionNumber())
            .gateway(entity.getPaymentMethod())
            .amount(entity.getAmount())
            .status(entity.getStatus())
            .createdAt(entity.getCreatedAt())
            .build();
    }
}
