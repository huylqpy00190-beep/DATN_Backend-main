package com.java.fashionshop.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.bean.PromotionBean;
import com.java.fashionshop.dto.ProductPromotionDTO;
import com.java.fashionshop.dto.PromotionDTO;
import com.java.fashionshop.entity.PromotionEntity;
import com.java.fashionshop.jpa.JpaPromotions;

@Service
public class PromotionService {

    @Autowired
    private JpaPromotions promotionRepo;
    
    public Page<PromotionDTO> findAllDtoPaging(Pageable pageable) {
        return promotionRepo.findAll(pageable).map(this::convertToDTO);
    }
    public List<PromotionDTO> findAllDto() {
        List<PromotionEntity> entities = promotionRepo.findAll();

        return entities.stream().map(entity -> {
            PromotionDTO dto = new PromotionDTO();
            dto.setId(entity.getPromotionId());
            dto.setCode(entity.getPromotionCode());
            dto.setDescription(entity.getDescription());
            dto.setDiscountAmount(0.0); // PromotionEntity không có field này
            dto.setStartDate(entity.getStartDate());
            dto.setEndDate(entity.getEndDate());
            dto.setStatus(entity.getIsActive());

            // Gắn danh sách ProductPromotion nếu có
            if (entity.getPromotionProducts() != null) {
                List<ProductPromotionDTO> ppDtos = entity.getPromotionProducts().stream().map(pp -> {
                    ProductPromotionDTO ppDto = new ProductPromotionDTO();
                    ppDto.setId(pp.getPromotionProductId());
                    ppDto.setProductVariantId(pp.getProductVariant().getProductVariantId());
//                    ppDto.setQuantityLimit(pp.getQuantityLimit());
                    return ppDto;
                }).collect(Collectors.toList());
                dto.setProductPromotions(ppDtos);
            }

            return dto;
        }).collect(Collectors.toList());
    }



    public List<PromotionDTO> findAll() {
        return promotionRepo.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<PromotionEntity> findAlll() {
        return promotionRepo.findAll();
    }

    public PromotionDTO findById(Integer id) {
        return promotionRepo.findById(id).map(this::convertToDTO).orElse(null);
    }

    public PromotionDTO save(PromotionBean bean) {
        PromotionEntity entity = new PromotionEntity();
        entity.setPromotionCode(bean.getCode());
        entity.setPromotionName(bean.getDescription());
        entity.setDescription(bean.getDescription());
        entity.setStartDate(bean.getStartDate());
        entity.setEndDate(bean.getEndDate());
        entity.setIsActive(bean.getStatus());
        return convertToDTO(promotionRepo.save(entity));
    }
    
    public PromotionDTO update(Integer id, PromotionBean bean) {
        PromotionEntity entity = promotionRepo.findById(id).orElse(null);
        if (entity == null) return null;

        entity.setPromotionCode(bean.getCode());
        entity.setPromotionName(bean.getDescription());
        entity.setDescription(bean.getDescription());
        entity.setStartDate(bean.getStartDate());
        entity.setEndDate(bean.getEndDate());
        entity.setIsActive(bean.getStatus());

        return convertToDTO(promotionRepo.save(entity));
    }


    public void delete(Integer id) {
        promotionRepo.deleteById(id);
    }

    public PromotionDTO convertToDTO(PromotionEntity entity) {
        PromotionDTO dto = new PromotionDTO();
        dto.setId(entity.getPromotionId());
        dto.setCode(entity.getPromotionCode());
        dto.setDescription(entity.getDescription());
        dto.setDiscountAmount(0.0);
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setStatus(entity.getIsActive());

        List<ProductPromotionDTO> productDTOs = (entity.getPromotionProducts() != null)
        	    ? entity.getPromotionProducts().stream().map(p -> {
        	        ProductPromotionDTO pd = new ProductPromotionDTO();
        	        pd.setId(p.getPromotionProductId());
//        	        pd.setQuantityLimit(p.getQuantityLimit());
        	        if (p.getProductVariant() != null) {
        	            pd.setProductVariantId(p.getProductVariant().getProductVariantId());
        	        }
        	        return pd;
        	    }).collect(Collectors.toList())
        	    : List.of();

        	dto.setProductPromotions(productDTOs);
        return dto;
    }
}

