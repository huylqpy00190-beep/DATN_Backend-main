package com.java.fashionshop.repository;

import com.java.fashionshop.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PaymentMethodEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethodEntity, Integer> {
    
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
