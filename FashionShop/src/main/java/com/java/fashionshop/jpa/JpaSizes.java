package com.java.fashionshop.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.java.fashionshop.entity.SizeEntity;

public interface JpaSizes extends JpaRepository<SizeEntity, Integer> {
	boolean existsBySizeNameIgnoreCase(String sizeName);

	Page<SizeEntity> findAll(Pageable pageable);
	
	Page<SizeEntity> findBySizeNameContainingIgnoreCase(String keyword, Pageable pageable);

}
