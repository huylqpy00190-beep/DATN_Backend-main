package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for PaymentMethodEntity
 * Maps to payment_methods table
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public interface JpaPaymentMethod extends JpaRepository<PaymentMethodEntity, Integer> {
    
    /**
     * Tìm payment method theo code
     */
    Optional<PaymentMethodEntity> findByMethodCode(String methodCode);
    
    /**
     * Tìm tất cả payment method active
     */
    List<PaymentMethodEntity> findByIsActiveTrueOrderByDisplayOrderAsc();
    
    /**
     * Kiểm tra payment method đã tồn tại
     */
    boolean existsByMethodCode(String methodCode);
}
