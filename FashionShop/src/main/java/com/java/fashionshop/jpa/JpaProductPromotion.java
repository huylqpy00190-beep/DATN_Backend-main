package com.java.fashionshop.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.entity.PromotionProductEntity;

public interface JpaProductPromotion extends JpaRepository<PromotionProductEntity, Integer> {
	List<PromotionProductEntity> findByPromotion_PromotionId(Integer promotionId);
	List<PromotionProductEntity> findByProductVariant_ProductVariantId(Integer productVariantId);
	Page<PromotionProductEntity> findByPromotion_PromotionId(Integer promotionId, Pageable pageable);
}
