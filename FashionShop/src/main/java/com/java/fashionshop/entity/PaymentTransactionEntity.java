package com.java.fashionshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity cho bảng payment_transactions
 * Lưu toàn bộ giao dịch thanh toán từ các gateway
 * Maps to: payment_transactions table in FashionShop_3NF database
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
@Entity
@Table(name = "payment_transactions", indexes = {
    @Index(name = "IX_PaymentTransactions_Order", columnList = "order_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;
    
    @Column(name = "transaction_number", nullable = false, unique = true, length = 50)
    private String transactionNumber; // Mã giao dịch nội bộ
    
    @Column(name = "payment_method", nullable = false, length = 50)
    private String paymentMethod; // VNPAY, MOMO, COD, BANK_TRANSFER
    
    @Column(name = "gateway_transaction_id", length = 255)
    private String gatewayTransactionId; // ID từ gateway
    
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "status", nullable = false, length = 20)
    private String status; // PENDING, SUCCESS, FAILED (theo DB schema)
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "PENDING";
        }
    }
}
