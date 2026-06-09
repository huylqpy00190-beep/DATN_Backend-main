package com.java.fashionshop.jpa;

import com.java.fashionshop.entity.ProductViewEntity;
import com.java.fashionshop.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface JpaProductViews extends JpaRepository<ProductViewEntity, Long> {
    
    List<ProductViewEntity> findTop10ByUserOrderByViewedAtDesc(UserEntity user); 
    Page<ProductViewEntity> findByUserOrderByViewedAtDesc(UserEntity user, Pageable pageable);
}
