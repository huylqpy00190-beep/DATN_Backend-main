package com.java.fashionshop.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.ProductImageEntity;

@Repository
public interface JpaProductImage extends JpaRepository<ProductImageEntity, Integer> {
    
    List<ProductImageEntity> findByProduct_ProductId(Integer productId);
    
    void deleteByProduct_ProductId(Integer productId);
}
