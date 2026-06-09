package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.java.fashionshop.entity.PromotionEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JpaPromotions extends JpaRepository<PromotionEntity, Integer> {
    Page<PromotionEntity> findAll(Pageable pageable);
}

