package com.java.fashionshop.services;

import com.java.fashionshop.bean.ProductBean;
import com.java.fashionshop.dto.ProductDTO;
import com.java.fashionshop.dto.ProductVariantDTO;
import com.java.fashionshop.dto.SystemProductStatsDTO;
import com.java.fashionshop.entity.CategoryEntity;
import com.java.fashionshop.entity.ProductEntity;
import com.java.fashionshop.entity.ProductImageEntity;
import com.java.fashionshop.jpa.JpaCartDetail;
import com.java.fashionshop.jpa.JpaCategory;
import com.java.fashionshop.jpa.JpaFavorite;
import com.java.fashionshop.jpa.JpaProduct;
import com.java.fashionshop.jpa.JpaProductImage;
import com.java.fashionshop.jpa.JpaProductViews;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductService {

	@Autowired
	private JpaProduct jpaProduct;

	@Autowired
	private JpaCategory jpaCategory;
	@Autowired
	private JpaFavorite jpaFavorite;
	@Autowired
	private JpaProductViews jpaProductViews;
	@Autowired
	private JpaCartDetail jpaCartDetail;
	@Autowired
	private JpaProductImage jpaProductImage;
	
	@Autowired
	private ProductVariantService productVariantService;

	// Lấy tất cả sản phẩm
	public List<ProductBean> findAll() {
		List<ProductEntity> products = jpaProduct.findAll();
		return products.stream().map(this::convertToBean).collect(Collectors.toList());
	}

	public Page<ProductDTO> getPaginatedProducts(Pageable pageable) {
		Page<ProductEntity> productPage = jpaProduct.findAll(pageable);

		// Chuyển đổi entity -> DTO, và chỉ giữ lại các sản phẩm có variant
		List<ProductDTO> filteredDTOs = productPage.stream().map(this::convertToDTO)
				.filter(dto -> dto.getVariants() != null && !dto.getVariants().isEmpty())
				.filter(dto -> Boolean.TRUE.equals(dto.getStatus()) && Boolean.TRUE.equals(dto.getCategoryStatus()))
				.toList();

		// Trả về Page thủ công (nếu đã filter mất phần tử)
		return new PageImpl<>(filteredDTOs, pageable, productPage.getTotalElements());
	}

	// Tìm sản phẩm theo ID
	public ProductBean findById(Integer id) {
		return jpaProduct.findById(id).map(this::convertToBean).orElse(null);
	}

	// Lưu hoặc cập nhật sản phẩm
	@Transactional
	public ProductEntity save(ProductBean bean) {
		if (bean.getName() == null || bean.getName().trim().isEmpty()) {
			throw new IllegalArgumentException("Tên sản phẩm trống");
		}

		if (bean.getDescription() == null || bean.getDescription().trim().isEmpty()) {
			throw new IllegalArgumentException("Mô tả sản phẩm trống");
		}

		if (bean.getCategoryId() == null) {
			throw new IllegalArgumentException("Chưa chọn danh mục");
		}

		// Kiểm tra trùng tên (trừ trường hợp cập nhật chính nó)
		boolean isDuplicate = jpaProduct.findAll().stream().anyMatch(p -> p.getProductName().equalsIgnoreCase(bean.getName())
				&& (bean.getProductId() == null || !p.getProductId().equals(bean.getProductId())));

		if (isDuplicate) {
			throw new IllegalArgumentException("Tên sản phẩm đã tồn tại");
		}

		ProductEntity entity;
		boolean isNew = (bean.getProductId() == null);

		if (isNew) {
			entity = new ProductEntity();
			entity.setViewCount(0); // Khởi tạo viewCount
		} else {
			entity = jpaProduct.findById(bean.getProductId())
					.orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));
		}

		entity.setProductName(bean.getName().trim());
		entity.setDescription(bean.getDescription().trim());
		entity.setStatus(bean.getStatus() != null ? bean.getStatus() : true);

		CategoryEntity category = jpaCategory.findById(bean.getCategoryId())
				.orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục"));
		entity.setCategory(category);

		return jpaProduct.save(entity);
	}

	// Lấy tất cả sản phẩm dưới dạng entity
	public List<ProductEntity> getAllEntity() {
		return jpaProduct.findAll();
	}

	// Tìm sản phẩm theo ID dưới dạng entity
	public ProductEntity findEntityById(Integer id) {
		return jpaProduct.findById(id).orElse(null);
	}

	// Chuyển đổi ProductEntity sang ProductBean
	private ProductBean convertToBean(ProductEntity entity) {
		ProductBean bean = new ProductBean();
		bean.setProductId(entity.getProductId());
		bean.setName(entity.getProductName());
		bean.setDescription(entity.getDescription());
		bean.setStatus(entity.getStatus());
		bean.setCategoryId(entity.getCategory().getCategoryId());
		return bean;
	}

		public ProductDTO convertToDTO(ProductEntity product) {
		ProductDTO dto = new ProductDTO();
		dto.setProductId(product.getProductId());
		dto.setName(product.getProductName());
		dto.setDescription(product.getDescription());
		dto.setStatus(product.getStatus());
		dto.setDateCreated(product.getCreatedAt());

		if (product.getCategory() != null) {
			dto.setCategoryId(product.getCategory().getCategoryId());
			dto.setCategoryName(product.getCategory().getCategoryName());
			dto.setCategoryStatus(product.getCategory().getStatus());
		}

		// 1️⃣ Lấy số lượt yêu thích
		Long favoriteCount = jpaFavorite.countByProductId(product.getProductId());
		dto.setFavoriteCount(favoriteCount != null ? favoriteCount.intValue() : 0);

		// 2️⃣ Lấy số lượt xem
		dto.setViewCount(product.getViewCount() != null ? product.getViewCount() : 0);

		// 3️⃣ Lấy số lượt trong giỏ hàng
		Integer cartCount = jpaCartDetail.countByProductId(product.getProductId());
		dto.setCartCount(cartCount != null ? cartCount : 0);

		// 4️⃣ Danh sách biến thể
		if (product.getVariants() != null) {
			List<ProductVariantDTO> variantDTOs = product.getVariants().stream().map(variant -> {
				ProductVariantDTO variantDTO = new ProductVariantDTO();
				variantDTO.setProductVariantId(variant.getProductVariantId());
				variantDTO.setStock(variant.getStock());
				variantDTO.setPrice(variant.getPrice());
				variantDTO.setImageName(variant.getImageUrl());

				if (variant.getColor() != null) {
					variantDTO.setColorId(variant.getColor().getColorId());
					variantDTO.setColorName(variant.getColor().getColorName());
				}

				if (variant.getSize() != null) {
					variantDTO.setSizeId(variant.getSize().getSizeId());
					variantDTO.setSizeName(variant.getSize().getSizeName());
				}
				
				// 🆕 Lấy danh sách 3 ảnh của variant
				List<String> imageUrls = productVariantService.getVariantImageUrls(variant.getProductVariantId());
				variantDTO.setImageUrls(imageUrls);

				return variantDTO;
			}).toList();

			dto.setVariants(variantDTOs);
			
			// 🆕 Lấy ảnh từ variant đầu tiên cho product
			if (!variantDTOs.isEmpty()) {
				dto.setImageUrls(variantDTOs.get(0).getImageUrls());
			}
		} else {
			dto.setVariants(List.of());
		}

		return dto;
	}

	public Page<ProductEntity> findTopNewestProductsWithVariants(Pageable pageable) {
		return jpaProduct.findAllByStatusTrueOrderByCreatedAtDesc(pageable);
	}
	public List<ProductDTO> findTop8NewestProductsWithVariants() {
	    return jpaProduct.findTop8ByStatusTrueOrderByCreatedAtDesc()
	            .stream()
	            .map(this::convertToDTO)
	            .filter(dto -> dto.getVariants() != null && !dto.getVariants().isEmpty())
	            .filter(dto -> Boolean.TRUE.equals(dto.getStatus()) && Boolean.TRUE.equals(dto.getCategoryStatus()))
	            .toList();
	}
	
	// Tìm sản phẩm theo danh mục
	public List<ProductEntity> findByCategoryId(Integer categoryId) {
		return jpaProduct.findByCategory_CategoryId(categoryId);
	}

	public Page<ProductDTO> searchProductsByNamePaged(String keyword, Pageable pageable) {
		Page<ProductEntity> entities = jpaProduct.searchByNameOrCategoryPaged(keyword, pageable);

		List<ProductDTO> filtered = entities.stream().filter(p -> p.getVariants() != null && !p.getVariants().isEmpty())
				.map(this::convertToDTO).toList();

		return new PageImpl<>(filtered, pageable, entities.getTotalElements());
	}

	public Page<ProductDTO> getRelatedProducts(Integer categoryId, Integer excludeProductId, Pageable pageable) {
		List<ProductEntity> relatedProducts = findByCategoryId(categoryId);

		List<ProductDTO> filtered = relatedProducts.stream()
				.filter(p -> excludeProductId == null || !p.getProductId().equals(excludeProductId))
				.filter(p -> p.getVariants() != null && !p.getVariants().isEmpty()).map(this::convertToDTO).toList();

		// Tính chỉ mục bắt đầu và kết thúc theo page
		int start = (int) pageable.getOffset();
		int end = Math.min(start + pageable.getPageSize(), filtered.size());

		List<ProductDTO> paginatedList = (start <= end) ? filtered.subList(start, end) : List.of();

		return new PageImpl<>(paginatedList, pageable, filtered.size());
	}

	public SystemProductStatsDTO getSystemProductStats() {
		List<ProductEntity> products = jpaProduct.findAll();

		int totalVariants = 0;
		long totalStock = 0;

		for (ProductEntity product : products) {
			if (product.getVariants() != null) {
				totalVariants += product.getVariants().size();
				totalStock += product.getVariants().stream().mapToLong(v -> v.getStock() != null ? v.getStock() : 0)
						.sum();
			}
		}

		SystemProductStatsDTO stats = new SystemProductStatsDTO();
		stats.setTotalVariants(totalVariants);
		stats.setTotalStock(totalStock);

		return stats;
	}

	/**
	 * Save product images
	 */
	@Transactional
	public void saveProductImages(Integer productId, List<MultipartFile> images) {
		ProductEntity product = jpaProduct.findById(productId)
				.orElseThrow(() -> new IllegalArgumentException("Product not found"));

		int maxImages = Math.min(images.size(), 3); // Giới hạn 3 ảnh
		
		for (int i = 0; i < maxImages; i++) {
			MultipartFile file = images.get(i);
			if (file != null && !file.isEmpty()) {
				try {
					// Save file to disk
					String fileName = saveImageFile(file);
					
					// Save to database
					ProductImageEntity imageEntity = new ProductImageEntity();
					imageEntity.setProduct(product);
					imageEntity.setImageUrl(fileName);
					imageEntity.setIsPrimary(i == 0); // First image is primary
					imageEntity.setDisplayOrder(i);
					
					jpaProductImage.save(imageEntity);
				} catch (Exception e) {
					throw new RuntimeException("Failed to save image: " + e.getMessage());
				}
			}
		}
	}

	/**
	 * Delete product images
	 */
	@Transactional
	public void deleteProductImages(Integer productId) {
		List<ProductImageEntity> images = jpaProductImage.findByProduct_ProductId(productId);
		
		for (ProductImageEntity image : images) {
			// Delete file from disk
			deleteImageFile(image.getImageUrl());
			// Delete from database
			jpaProductImage.delete(image);
		}
	}

	/**
	 * Save image file to disk
	 */
	private String saveImageFile(MultipartFile file) throws IOException {
		String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
		Path uploadPath = Paths.get("images");
		
		if (!Files.exists(uploadPath)) {
			Files.createDirectories(uploadPath);
		}
		
		Path filePath = uploadPath.resolve(fileName);
		Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
		
		return fileName;
	}

	/**
	 * Delete image file from disk
	 */
	private void deleteImageFile(String fileName) {
		try {
			Path filePath = Paths.get("images").resolve(fileName);
			Files.deleteIfExists(filePath);
		} catch (IOException e) {
			// Log error but don't throw exception
			System.err.println("Failed to delete image file: " + fileName);
		}
	}

}