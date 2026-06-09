package com.java.fashionshop.repository;

import com.java.fashionshop.entity.PaymentTransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho PaymentTransactionEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, Long> {
    
    /**
     * Tìm transaction theo transaction number
     */
    Optional<PaymentTransactionEntity> findByTransactionNumber(String transactionNumber);
    
    /**
     * Tìm tất cả transaction của một order
     */
    List<PaymentTransactionEntity> findByOrder_OrderIdOrderByCreatedAtDesc(Integer orderId);
    
    /**
     * Tìm transaction theo order và status
     */
    Optional<PaymentTransactionEntity> findByOrder_OrderIdAndStatus(Integer orderId, String status);
    
    /**
     * Tìm transaction theo payment method
     */
    Page<PaymentTransactionEntity> findByPaymentMethodOrderByCreatedAtDesc(String paymentMethod, Pageable pageable);
    
    /**
     * Tìm transaction theo status
     */
    Page<PaymentTransactionEntity> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    
    /**
     * Tìm transaction theo khoảng thời gian
     */
    Page<PaymentTransactionEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(
        LocalDateTime startDate,
        LocalDateTime endDate,
        Pageable pageable
    );
    
    /**
     * Tìm transaction theo payment method và status
     */
    Page<PaymentTransactionEntity> findByPaymentMethodAndStatusOrderByCreatedAtDesc(
        String paymentMethod,
        String status,
        Pageable pageable
    );
    
    /**
     * Kiểm tra transaction number đã tồn tại chưa
     */
    boolean existsByTransactionNumber(String transactionNumber);
    
    /**
     * Đếm số lượng transaction theo status
     */
    Long countByStatus(String status);
    
    /**
     * Đếm số lượng transaction theo payment method
     */
    Long countByPaymentMethod(String paymentMethod);
    
    /**
     * Tính tổng tiền theo payment method và status
     */
    @Query("SELECT SUM(p.amount) FROM PaymentTransactionEntity p " +
           "WHERE p.paymentMethod = :paymentMethod AND p.status = :status")
    Double sumAmountByPaymentMethodAndStatus(
        @Param("paymentMethod") String paymentMethod,
        @Param("status") String status
    );
}
