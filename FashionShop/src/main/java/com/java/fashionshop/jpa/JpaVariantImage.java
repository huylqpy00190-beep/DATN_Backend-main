package com.java.fashionshop.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.java.fashionshop.entity.VariantImageEntity;

@Repository
public interface JpaVariantImage extends JpaRepository<VariantImageEntity, Integer> {
    
    List<VariantImageEntity> findByProductVariant_ProductVariantIdOrderByDisplayOrderAsc(Integer productVariantId);
    
    void deleteByProductVariant_ProductVariantId(Integer productVariantId);
}
