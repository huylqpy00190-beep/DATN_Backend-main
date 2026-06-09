package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.entity.ColorEntity;

public interface JpaColors extends JpaRepository<ColorEntity, Integer> {
	boolean existsByColorNameIgnoreCase(String colorName);

	Page<ColorEntity> findAll(Pageable pageable);
	
	Page<ColorEntity> findByColorNameContainingIgnoreCase(String keyword, Pageable pageable);


}
