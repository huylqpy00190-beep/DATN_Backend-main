package com.java.fashionshop.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.entity.ColorEntity;
import com.java.fashionshop.entity.SizeEntity;
import com.java.fashionshop.jpa.JpaColors;
import com.java.fashionshop.jpa.JpaSizes;

@Service
public class AttributeService {

    @Autowired
    private JpaColors jpaColors;

    @Autowired
    private JpaSizes jpaSizes;

    // Color Methods
    public Page<ColorEntity> getAllColors(Pageable pageable) {
        return jpaColors.findAll(pageable);
    }
    
    
    //tim kiem theo ten
    public Page<ColorEntity> searchColorsByName(String keyword, Pageable pageable) {
        return jpaColors.findByColorNameContainingIgnoreCase(keyword, pageable);
    }
    public Page<SizeEntity> searchSizesByName(String keyword, Pageable pageable) {
        return jpaSizes.findBySizeNameContainingIgnoreCase(keyword, pageable);
    }

    
    
    public Optional<ColorEntity> getColorById(Integer id) {
        return jpaColors.findById(id);
    }

    public ColorEntity addColor(ColorEntity color) {
        return jpaColors.save(color);
    }

    public ColorEntity updateColor(Integer id, ColorEntity updatedColor) {
        updatedColor.setColorId(id);
        return jpaColors.save(updatedColor);
    }
    
    public void deleteColor(ColorEntity color) {
        jpaColors.delete(color);
    }


    // Size Methods
    public Page<SizeEntity> getAllSizes(Pageable pageable) {
        return jpaSizes.findAll(pageable);
    }

    public Optional<SizeEntity> getSizeById(Integer id) {
        return jpaSizes.findById(id);
    }

    public SizeEntity addSize(SizeEntity size) {
        return jpaSizes.save(size);
    }

    public SizeEntity updateSize(Integer id, SizeEntity updatedSize) {
        updatedSize.setSizeId(id);
        return jpaSizes.save(updatedSize);
    }
    
    public void deleteSize(SizeEntity size) {
        jpaSizes.delete(size);
    }

 // AttributeService.java

    public boolean existsColorName(String colorName) {
        return jpaColors.existsByColorNameIgnoreCase(colorName.trim());
    }

    public boolean existsSizeName(String sizeName) {
        return jpaSizes.existsBySizeNameIgnoreCase(sizeName.trim());
    }
    
 // Color Methods
    public List<ColorEntity> getAllColorsList() {
        return jpaColors.findAll();
    }

    // Size Methods
    public List<SizeEntity> getAllSizesList() {
        return jpaSizes.findAll();
    }

}
