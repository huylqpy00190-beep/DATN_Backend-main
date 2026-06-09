package com.java.fashionshop.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.java.fashionshop.bean.ProductBean;
import com.java.fashionshop.bean.ProductVariantBean;
import com.java.fashionshop.dto.ProductDTO;
import com.java.fashionshop.dto.ProductStockDTO;
import com.java.fashionshop.dto.ProductVariantDTO;
import com.java.fashionshop.dto.SystemProductStatsDTO;
import com.java.fashionshop.entity.ColorEntity;
import com.java.fashionshop.entity.ProductEntity;
import com.java.fashionshop.entity.ProductImageEntity;
import com.java.fashionshop.entity.ProductVariantEntity;
import com.java.fashionshop.entity.SizeEntity;
import com.java.fashionshop.jpa.JpaCartDetail;
import com.java.fashionshop.jpa.JpaColors;
import com.java.fashionshop.jpa.JpaFavorite;
import com.java.fashionshop.jpa.JpaProduct;
import com.java.fashionshop.jpa.JpaProductVariant;
import com.java.fashionshop.jpa.JpaProductViews;
import com.java.fashionshop.jpa.JpaSizes;
import com.java.fashionshop.services.CategoryService;
import com.java.fashionshop.services.ProductService;
import com.java.fashionshop.services.ProductVariantService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ManageProductController {

	@Autowired
	private CategoryService categoryService;
	
	@Autowired
	private JpaFavorite jpaFavorite;
	
	@Autowired
	private JpaProductViews jpaProductViews;
	
	@Autowired
	private JpaCartDetail jpaCartDetail;

	@Autowired
	private ProductService productService;

	@Autowired
	private JpaProduct jpaProduct;

	@Autowired
	private ProductVariantService productVariantService;

	@Autowired
	private JpaColors jpaColors;

	@Autowired
	private JpaSizes jpaSizes;
	@Autowired
	private JpaProductVariant jpaProductVariant;

	@GetMapping("/colors")
	public ResponseEntity<List<ColorEntity>> getAllColors() {
		return ResponseEntity.ok(jpaColors.findAll());
	}

	@GetMapping("/sizes")
	public ResponseEntity<List<SizeEntity>> getAllSizes() {
		return ResponseEntity.ok(jpaSizes.findAll());
	}

	@GetMapping("/productss")
	public List<ProductDTO> getAllProduct() {
		return jpaProduct.findAll().stream().map(this::convertToDTO).toList();
	}

	@GetMapping("/total-stock/{id}")
	public ResponseEntity<ProductStockDTO> getTotalStockByProductId(@PathVariable("id") Integer productId) {
		Long totalStock = jpaProduct.getTotalStockByProductId(productId);

		if (totalStock != null) {
			return ResponseEntity.ok(new ProductStockDTO(productId, totalStock));
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	// Alias endpoint for frontend compatibility
	@GetMapping("/product-stocks")
	public ResponseEntity<?> getAllProductStocks() {
		// Return all products with their stock information
		List<ProductEntity> products = jpaProduct.findAll();
		List<ProductStockDTO> stockList = products.stream()
			.map(product -> {
				Long totalStock = jpaProduct.getTotalStockByProductId(product.getProductId());
				return new ProductStockDTO(product.getProductId(), totalStock != null ? totalStock : 0L);
			})
			.toList();
		return ResponseEntity.ok(stockList);
	}

	@GetMapping("/products")
	public ResponseEntity<?> getAllProductsPaged(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
		Page<ProductEntity> productPage = jpaProduct.findAll(pageable);

		List<ProductDTO> productDTOs = productPage.getContent().stream().map(this::convertToDTO).toList();

		return ResponseEntity.ok(new java.util.HashMap<String, Object>() {
			{
				put("products", productDTOs);
				put("totalPages", productPage.getTotalPages());
				put("totalElements", productPage.getTotalElements());
				put("currentPage", productPage.getNumber());
			}
		});
	}

	@GetMapping("/products/{id}")
	public ResponseEntity<?> getProductById(@PathVariable("id") Integer id) {
		ProductEntity product = productService.findEntityById(id);
		if (product == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy sản phẩm");
		}
		return ResponseEntity.ok(convertToDTO(product));
	}

	@PostMapping("/products")
	public ResponseEntity<?> addProduct(
			@RequestParam("name") String name,
			@RequestParam("description") String description,
			@RequestParam("status") Boolean status,
			@RequestParam("categoryId") Integer categoryId,
			@RequestParam(value = "images", required = false) List<MultipartFile> images) {
		
		try {
			// Validate
			if (name == null || name.trim().isEmpty()) {
				return ResponseEntity.badRequest().body("name: Tên sản phẩm không được để trống");
			}
			if (categoryId == null) {
				return ResponseEntity.badRequest().body("categoryId: Vui lòng chọn danh mục");
			}
			if (description == null || description.trim().isEmpty()) {
				return ResponseEntity.badRequest().body("description: Mô tả không được để trống");
			}
			if (description.length() > 850) {
				return ResponseEntity.badRequest().body("description: Mô tả không được vượt quá 850 ký tự");
			}

			// Create ProductBean
			ProductBean productBean = new ProductBean();
			productBean.setName(name);
			productBean.setDescription(description);
			productBean.setStatus(status != null ? status : true);
			productBean.setCategoryId(categoryId);

			// Save product
			ProductEntity saved = productService.save(productBean);

			// Save images if provided
			if (images != null && !images.isEmpty()) {
				productService.saveProductImages(saved.getProductId(), images);
			}

			return ResponseEntity.ok(convertToDTO(saved));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Lỗi hệ thống: " + e.getMessage());
		}
	}

	@PutMapping("/products/{id}")
	public ResponseEntity<?> updateProduct(
			@PathVariable("id") Integer id,
			@RequestParam("name") String name,
			@RequestParam("description") String description,
			@RequestParam("status") Boolean status,
			@RequestParam("categoryId") Integer categoryId,
			@RequestParam(value = "images", required = false) List<MultipartFile> images) {
		
		try {
			// Validate
			if (name == null || name.trim().isEmpty()) {
				return ResponseEntity.badRequest().body("name: Tên sản phẩm không được để trống");
			}
			if (categoryId == null) {
				return ResponseEntity.badRequest().body("categoryId: Vui lòng chọn danh mục");
			}
			if (description == null || description.trim().isEmpty()) {
				return ResponseEntity.badRequest().body("description: Mô tả không được để trống");
			}
			if (description.length() > 850) {
				return ResponseEntity.badRequest().body("description: Mô tả không được vượt quá 850 ký tự");
			}

			// Create ProductBean
			ProductBean productBean = new ProductBean();
			productBean.setProductId(id);
			productBean.setName(name);
			productBean.setDescription(description);
			productBean.setStatus(status != null ? status : true);
			productBean.setCategoryId(categoryId);

			// Update product
			ProductEntity updated = productService.save(productBean);

			// Update images if provided
			if (images != null && !images.isEmpty()) {
				// Delete old images first
				productService.deleteProductImages(id);
				// Save new images
				productService.saveProductImages(id, images);
			}

			return ResponseEntity.ok(convertToDTO(updated));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Lỗi hệ thống: " + e.getMessage());
		}
	}

	@GetMapping("/products/{productId}/variants")
	public ResponseEntity<List<ProductVariantDTO>> getVariantsByProductId(@PathVariable Integer productId) {
		List<ProductVariantEntity> variants = productVariantService.findEntityByProductId(productId);
		List<ProductVariantDTO> dtos = variants.stream().map(this::convertToDTO).toList();
		return ResponseEntity.ok(dtos);
	}

	@GetMapping("/product-variants/{id}")
	public ResponseEntity<?> getVariantById(@PathVariable Integer id) {
		ProductVariantEntity entity = productVariantService.findEntityById(id);
		if (entity == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy biến thể");
		}
		ProductVariantDTO dto = convertToDTO(entity);
		System.out.println("🔍 API /product-variants/" + id + " trả về:");
		System.out.println("   imageName: " + dto.getImageName());
		System.out.println("   imageUrls: " + dto.getImageUrls());
		return ResponseEntity.ok(dto);
	}

	@PostMapping("/product-variants")
	public ResponseEntity<?> addProductVariant(
			@RequestParam("productId") Integer productId,
			@RequestParam("colorId") Integer colorId,
			@RequestParam(value = "sizeId", required = false) Integer sizeId,
			@RequestParam("price") java.math.BigDecimal price,
			@RequestParam("stock") Integer stock,
			@RequestParam(value = "images", required = false) List<org.springframework.web.multipart.MultipartFile> images) {
		
		try {
			// Tạo bean
			ProductVariantBean bean = new ProductVariantBean();
			bean.setProductId(productId);
			bean.setColorId(colorId);
			bean.setSizeId(sizeId);
			bean.setPrice(price);
			bean.setStock(stock);
			
			// Lưu variant
			ProductVariantEntity saved = productVariantService.save(bean);
			
			// Lưu 3 ảnh nếu có
			if (images != null && !images.isEmpty()) {
				productVariantService.saveVariantImages(saved.getProductVariantId(), images);
			}
			
			return ResponseEntity.ok(convertToDTO(saved));
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống: " + e.getMessage());
		}
	}

	@PutMapping("/product-variants/update/{variantId}")
	public ResponseEntity<?> updateVariant(
			@PathVariable Integer variantId,
			@RequestParam(value = "productId", required = false) Integer productId,
			@RequestParam(value = "colorId", required = false) Integer colorId,
			@RequestParam(value = "sizeId", required = false) Integer sizeId,
			@RequestParam(value = "price", required = false) BigDecimal price,
			@RequestParam(value = "stock", required = false) Integer stock,
			@RequestParam(value = "images", required = false) List<MultipartFile> images) {

		try {
			// Tạo bean từ params
			ProductVariantBean bean = new ProductVariantBean();
			bean.setProductId(productId);
			bean.setColorId(colorId);
			bean.setSizeId(sizeId);
			bean.setPrice(price);
			bean.setStock(stock);
			
			// Update variant
			ProductVariantEntity updated = productVariantService.update(variantId, bean);
			
			// 🆕 Nếu có ảnh mới, xóa ảnh cũ và thêm ảnh mới
			if (images != null && !images.isEmpty()) {
				// Xóa tất cả ảnh cũ
				productVariantService.deleteVariantImages(variantId);
				
				// Thêm 3 ảnh mới
				productVariantService.saveVariantImages(variantId, images);
			}
			
			return ResponseEntity.ok("Cập nhật biến thể thành công.");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Lỗi dữ liệu: " + e.getMessage());
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống: " + e.getMessage());
		}
	}

	@DeleteMapping("/product-variants/{id}")
	public ResponseEntity<?> deleteProductVariant(@PathVariable Integer id) {
		try {
			productVariantService.deleteById(id);
			return ResponseEntity.ok("Đã xóa thành công");
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống: " + e.getMessage());
		}
	}
	
	@GetMapping("/product/system-stats")
	public ResponseEntity<SystemProductStatsDTO> getSystemStats() {
	    try {
	        SystemProductStatsDTO stats = productService.getSystemProductStats();
	        return ResponseEntity.ok(stats);
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(null);
	    }
	}

	public ProductDTO convertToDTO(ProductEntity product) {
		ProductDTO dto = new ProductDTO();
		dto.setProductId(product.getProductId());
		dto.setName(product.getName());
		dto.setDescription(product.getDescription());
		dto.setStatus(product.getStatus());
		dto.setDateCreated(product.getDateCreated());

		if (product.getCategory() != null) {
			dto.setCategoryId(product.getCategory().getCategoryId());
			dto.setCategoryName(product.getCategory().getCategoryName());
			dto.setCategoryStatus(product.getCategory().isStatus());
		}

		// 1️⃣ Lấy số lượt yêu thích
		Long favoriteCount = jpaFavorite.countByProductId(product.getProductId());
		dto.setFavoriteCount(favoriteCount != null ? favoriteCount.intValue() : 0);

		// 2️⃣ Lấy số lượt xem
		dto.setViewCount(product.getViewCount() != null ? product.getViewCount() : 0);

		// 3️⃣ Lấy số lượt trong giỏ hàng
		Integer cartCount = jpaCartDetail.countByProductId(product.getProductId());
		dto.setCartCount(cartCount != null ? cartCount : 0);

		// 4️⃣ Lấy danh sách ảnh sản phẩm
		if (product.getImages() != null && !product.getImages().isEmpty()) {
			List<String> imageUrls = product.getImages().stream()
				.sorted((a, b) -> Integer.compare(
					a.getDisplayOrder() != null ? a.getDisplayOrder() : 0,
					b.getDisplayOrder() != null ? b.getDisplayOrder() : 0
				))
				.map(ProductImageEntity::getImageUrl)
				.toList();
			dto.setImageUrls(imageUrls);
		}

		// 5️⃣ Danh sách biến thể
		if (product.getVariants() != null) {
			List<ProductVariantDTO> variantDTOs = product.getVariants().stream().map(variant -> {
				ProductVariantDTO variantDTO = new ProductVariantDTO();
				variantDTO.setProductVariantId(variant.getProductVariantId());
				variantDTO.setStock(variant.getStock());
				variantDTO.setPrice(variant.getPrice());
				variantDTO.setImageName(variant.getImageName());

				if (variant.getColor() != null) {
					variantDTO.setColorId(variant.getColor().getColorId());
					variantDTO.setColorName(variant.getColor().getColorName());
				}

				if (variant.getSize() != null) {
					variantDTO.setSizeId(variant.getSize().getSizeId());
					variantDTO.setSizeName(variant.getSize().getSizeName());
				}

				return variantDTO;
			}).toList();

			dto.setVariants(variantDTOs);
		} else {
			dto.setVariants(List.of());
		}

		return dto;
	}

	private ProductVariantDTO convertToDTO(ProductVariantEntity variant) {
		ProductVariantDTO dto = new ProductVariantDTO();
		dto.setProductVariantId(variant.getProductVariantId());
		dto.setStock(variant.getStock());
		dto.setPrice(variant.getPrice());

		if (variant.getColor() != null) {
			dto.setColorId(variant.getColor().getColorId());
			dto.setColorName(variant.getColor().getColorName());
		}

		if (variant.getSize() != null) {
			dto.setSizeId(variant.getSize().getSizeId());
			dto.setSizeName(variant.getSize().getSizeName());
		}

		// Backward compatible: giữ imageName cũ
		if (variant.getImageName() != null) {
			dto.setImageName(variant.getImageName());
		}
		
		// 🆕 Lấy danh sách 3 ảnh
		List<String> imageUrls = productVariantService.getVariantImageUrls(variant.getProductVariantId());
		dto.setImageUrls(imageUrls);

		return dto;
	}

	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(BigDecimal.class, new CustomNumberEditor(BigDecimal.class, true));
	}

}
