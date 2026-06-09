package com.java.fashionshop.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.java.fashionshop.dto.CreateFlashSaleProductRequest;
import com.java.fashionshop.dto.CreateFlashSaleRequest;
import com.java.fashionshop.dto.FlashSaleDTO;
import com.java.fashionshop.dto.FlashSaleProductDTO;
import com.java.fashionshop.dto.FlashSalePurchaseRequest;
import com.java.fashionshop.dto.FlashSalePurchaseResponse;
import com.java.fashionshop.entity.FlashSaleEntity;
import com.java.fashionshop.entity.FlashSaleOrderEntity;
import com.java.fashionshop.entity.FlashSaleProductEntity;
import com.java.fashionshop.entity.FlashSaleUserPurchaseEntity;
import com.java.fashionshop.entity.ProductVariantEntity;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.enums.FlashSaleOrderStatus;
import com.java.fashionshop.enums.FlashSaleStatus;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaFlashSale;
import com.java.fashionshop.jpa.JpaFlashSaleOrder;
import com.java.fashionshop.jpa.JpaFlashSaleProduct;
import com.java.fashionshop.jpa.JpaFlashSaleUserPurchase;
import com.java.fashionshop.jpa.JpaProductVariant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@Transactional
public class FlashSaleServiceImpl implements FlashSaleService {
    
    private static final Logger logger = LoggerFactory.getLogger(FlashSaleServiceImpl.class);
    
    @Autowired
    private JpaFlashSale flashSaleRepository;
    
    @Autowired
    private JpaFlashSaleProduct flashSaleProductRepository;
    
    @Autowired
    private JpaFlashSaleOrder flashSaleOrderRepository;
    
    @Autowired
    private JpaFlashSaleUserPurchase userPurchaseRepository;
    
    @Autowired
    private JpaProductVariant productVariantRepository;
    
    @Autowired
    private UserService userService;
    
    @PersistenceContext
    private EntityManager entityManager;
    
    // ============================================
    // ADMIN OPERATIONS
    // ============================================
    
    @Override
    public FlashSaleDTO createFlashSale(CreateFlashSaleRequest request) {
        logger.info("Creating flash sale: {}", request.getName());
        
        // Validate time
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        
        FlashSaleEntity flashSale = new FlashSaleEntity();
        flashSale.setName(request.getName());
        flashSale.setDescription(request.getDescription());
        flashSale.setStartTime(request.getStartTime());
        flashSale.setEndTime(request.getEndTime());
        flashSale.setBannerImage(request.getBannerImage());
        flashSale.setIsEnabled(true);
        
        // Determine initial status
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(request.getStartTime())) {
            flashSale.setStatus(FlashSaleStatus.UPCOMING);
        } else if (now.isAfter(request.getEndTime())) {
            flashSale.setStatus(FlashSaleStatus.ENDED);
        } else {
            flashSale.setStatus(FlashSaleStatus.ACTIVE);
        }
        
        flashSale = flashSaleRepository.save(flashSale);
        logger.info("Flash sale created with ID: {}", flashSale.getFlashSaleId());
        
        return convertToDTO(flashSale);
    }
    
    @Override
    public FlashSaleDTO updateFlashSale(Integer id, CreateFlashSaleRequest request) {
        logger.info("Updating flash sale ID: {}", id);
        
        FlashSaleEntity flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        
        // Validate time
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        
        flashSale.setName(request.getName());
        flashSale.setDescription(request.getDescription());
        flashSale.setStartTime(request.getStartTime());
        flashSale.setEndTime(request.getEndTime());
        flashSale.setBannerImage(request.getBannerImage());
        
        flashSale = flashSaleRepository.save(flashSale);
        logger.info("Flash sale updated: {}", id);
        
        return convertToDTO(flashSale);
    }
    
    @Override
    public void deleteFlashSale(Integer id) {
        logger.info("Deleting flash sale ID: {}", id);
        
        FlashSaleEntity flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        
        // Check if there are any orders
        Long orderCount = flashSaleOrderRepository.countByFlashSale_FlashSaleId(id);
        if (orderCount > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot delete flash sale with existing orders");
        }
        
        flashSaleRepository.delete(flashSale);
        logger.info("Flash sale deleted: {}", id);
    }
    
    @Override
    public void enableFlashSale(Integer id) {
        logger.info("Enabling flash sale ID: {}", id);
        
        FlashSaleEntity flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        
        flashSale.setIsEnabled(true);
        flashSaleRepository.save(flashSale);
        logger.info("Flash sale enabled: {}", id);
    }
    
    @Override
    public void disableFlashSale(Integer id) {
        logger.info("Disabling flash sale ID: {}", id);
        
        FlashSaleEntity flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        
        flashSale.setIsEnabled(false);
        flashSaleRepository.save(flashSale);
        logger.info("Flash sale disabled: {}", id);
    }
    
    @Override
    public FlashSaleProductDTO addProductToFlashSale(Integer flashSaleId, CreateFlashSaleProductRequest request) {
        logger.info("Adding product variant {} to flash sale {}", request.getProductVariantId(), flashSaleId);
        
        FlashSaleEntity flashSale = flashSaleRepository.findById(flashSaleId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        
        ProductVariantEntity productVariant = productVariantRepository.findById(request.getProductVariantId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product variant not found"));
        
        // Check if product already exists in this flash sale
        if (flashSaleProductRepository.existsByFlashSale_FlashSaleIdAndProductVariant_ProductVariantId(
                flashSaleId, request.getProductVariantId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Product already exists in this flash sale");
        }
        
        // Validate flash sale price
        if (request.getFlashSalePrice().compareTo(request.getOriginalPrice()) >= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Flash sale price must be less than original price");
        }
        
        // Calculate discount percent
        BigDecimal discount = request.getOriginalPrice().subtract(request.getFlashSalePrice());
        BigDecimal discountPercent = discount.divide(request.getOriginalPrice(), 4, RoundingMode.HALF_UP)
                                            .multiply(BigDecimal.valueOf(100));
        
        FlashSaleProductEntity flashSaleProduct = new FlashSaleProductEntity();
        flashSaleProduct.setFlashSale(flashSale);
        flashSaleProduct.setProductVariant(productVariant);
        flashSaleProduct.setOriginalPrice(request.getOriginalPrice());
        flashSaleProduct.setFlashSalePrice(request.getFlashSalePrice());
        flashSaleProduct.setDiscountPercent(discountPercent);
        flashSaleProduct.setTotalQuantity(request.getTotalQuantity());
        flashSaleProduct.setRemainingQuantity(request.getTotalQuantity());
        flashSaleProduct.setSoldQuantity(0);
        flashSaleProduct.setMaxQuantityPerUser(request.getMaxQuantityPerUser());
        // displayOrder field removed - not in 3NF schema
        flashSaleProduct.setIsActive(true);
        
        flashSaleProduct = flashSaleProductRepository.save(flashSaleProduct);
        logger.info("Flash sale product created with ID: {}", flashSaleProduct.getFlashSaleProductId());
        
        return convertToProductDTO(flashSaleProduct);
    }
    
    @Override
    public FlashSaleProductDTO updateFlashSaleProduct(Integer flashSaleProductId, CreateFlashSaleProductRequest request) {
        logger.info("Updating flash sale product ID: {}", flashSaleProductId);
        
        FlashSaleProductEntity flashSaleProduct = flashSaleProductRepository.findById(flashSaleProductId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale product not found"));
        
        // Validate flash sale price
        if (request.getFlashSalePrice().compareTo(request.getOriginalPrice()) >= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Flash sale price must be less than original price");
        }
        
        // Calculate discount percent
        BigDecimal discount = request.getOriginalPrice().subtract(request.getFlashSalePrice());
        BigDecimal discountPercent = discount.divide(request.getOriginalPrice(), 4, RoundingMode.HALF_UP)
                                            .multiply(BigDecimal.valueOf(100));
        
        flashSaleProduct.setOriginalPrice(request.getOriginalPrice());
        flashSaleProduct.setFlashSalePrice(request.getFlashSalePrice());
        flashSaleProduct.setDiscountPercent(discountPercent);
        
        // Update quantity (be careful with sold quantity)
        int quantityDiff = request.getTotalQuantity() - flashSaleProduct.getTotalQuantity();
        flashSaleProduct.setTotalQuantity(request.getTotalQuantity());
        flashSaleProduct.setRemainingQuantity(flashSaleProduct.getRemainingQuantity() + quantityDiff);
        
        flashSaleProduct.setMaxQuantityPerUser(request.getMaxQuantityPerUser());
        // displayOrder field removed - not in 3NF schema
        
        flashSaleProduct = flashSaleProductRepository.save(flashSaleProduct);
        logger.info("Flash sale product updated: {}", flashSaleProductId);
        
        return convertToProductDTO(flashSaleProduct);
    }
    
    @Override
    public void removeProductFromFlashSale(Integer flashSaleProductId) {
        logger.info("Removing flash sale product ID: {}", flashSaleProductId);
        
        FlashSaleProductEntity flashSaleProduct = flashSaleProductRepository.findById(flashSaleProductId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale product not found"));
        
        // Check if there are any orders
        Long orderCount = flashSaleOrderRepository.countByFlashSaleProduct_FlashSaleProductId(flashSaleProductId);
        if (orderCount > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot remove product with existing orders");
        }
        
        flashSaleProductRepository.delete(flashSaleProduct);
        logger.info("Flash sale product removed: {}", flashSaleProductId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<FlashSaleDTO> getAllFlashSales() {
        logger.info("Getting all flash sales");
        return flashSaleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // ============================================
    // PUBLIC OPERATIONS
    // ============================================
    
    @Override
    @Transactional(readOnly = true)
    public List<FlashSaleDTO> getActiveFlashSales() {
        logger.info("Getting active flash sales");
        LocalDateTime now = LocalDateTime.now();
        return flashSaleRepository.findActiveFlashSales(now).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public FlashSaleDTO getFlashSaleById(Integer id) {
        logger.info("Getting flash sale by ID: {}", id);
        FlashSaleEntity flashSale = flashSaleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale not found"));
        return convertToDTO(flashSale);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<FlashSaleProductDTO> getFlashSaleProducts(Integer flashSaleId) {
        logger.info("Getting products for flash sale ID: {}", flashSaleId);
        return flashSaleProductRepository.findActiveProductsByFlashSaleId(flashSaleId).stream()
                .map(this::convertToProductDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public FlashSaleProductDTO getFlashSaleProductById(Integer id) {
        logger.info("Getting flash sale product by ID: {}", id);
        FlashSaleProductEntity flashSaleProduct = flashSaleProductRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale product not found"));
        return convertToProductDTO(flashSaleProduct);
    }
    
    // ============================================
    // CRITICAL: USER PURCHASE WITH OVERSELL PROTECTION
    // ============================================
    
    @Override
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public FlashSalePurchaseResponse purchaseFlashSaleProduct(FlashSalePurchaseRequest request) {
        logger.info("Processing flash sale purchase: productId={}, quantity={}", 
                request.getFlashSaleProductId(), request.getQuantity());
        
        // 1. Get authenticated user
        UserEntity user = userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized"));
        
        // 2. Lock flash sale product row (PESSIMISTIC WRITE LOCK)
        FlashSaleProductEntity flashSaleProduct = flashSaleProductRepository
                .findByIdWithLock(request.getFlashSaleProductId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Flash sale product not found"));
        
        // 3. Validate flash sale status
        if (!flashSaleProduct.getFlashSale().isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Flash sale không còn hoạt động");
        }
        
        if (!flashSaleProduct.getFlashSale().getIsEnabled()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Flash sale đã bị tắt");
        }
        
        // 4. Validate product is active
        if (!flashSaleProduct.getIsActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sản phẩm không còn trong flash sale");
        }
        
        // 5. Check remaining quantity
        if (flashSaleProduct.getRemainingQuantity() < request.getQuantity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sản phẩm đã hết hàng");
        }
        
        // 6. Check user purchase limit
        FlashSaleUserPurchaseEntity userPurchase = userPurchaseRepository
                .findByFlashSaleProduct_FlashSaleProductIdAndUser_UserId(
                        request.getFlashSaleProductId(), 
                        user.getUserId()
                )
                .orElse(null);
        
        int currentPurchased = userPurchase != null ? userPurchase.getPurchasedQuantity() : 0;
        if (currentPurchased + request.getQuantity() > flashSaleProduct.getMaxQuantityPerUser()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    String.format("Vượt quá giới hạn mua hàng. Bạn chỉ có thể mua tối đa %d sản phẩm", 
                            flashSaleProduct.getMaxQuantityPerUser()));
        }
        
        // 7. Update inventory (ATOMIC UPDATE)
        int updated = entityManager.createQuery(
                "UPDATE FlashSaleProductEntity fsp " +
                "SET fsp.remainingQuantity = fsp.remainingQuantity - :quantity, " +
                "    fsp.soldQuantity = fsp.soldQuantity + :quantity, " +
                "    fsp.updatedAt = :now " +
                "WHERE fsp.flashSaleProductId = :id " +
                "  AND fsp.remainingQuantity >= :quantity"
        )
        .setParameter("quantity", request.getQuantity())
        .setParameter("id", request.getFlashSaleProductId())
        .setParameter("now", LocalDateTime.now())
        .executeUpdate();
        
        if (updated == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Không thể cập nhật inventory. Sản phẩm có thể đã hết hàng");
        }
        
        // 8. Update user purchase tracking
        if (userPurchase == null) {
            userPurchase = new FlashSaleUserPurchaseEntity();
            userPurchase.setFlashSale(flashSaleProduct.getFlashSale());
            userPurchase.setFlashSaleProduct(flashSaleProduct);
            userPurchase.setUser(user);
            userPurchase.setPurchasedQuantity(request.getQuantity());
        } else {
            userPurchase.setPurchasedQuantity(
                    userPurchase.getPurchasedQuantity() + request.getQuantity()
            );
        }
        userPurchase.setLastPurchaseAt(LocalDateTime.now());
        userPurchaseRepository.save(userPurchase);
        
        // 9. Create flash sale order tracking
        BigDecimal totalAmount = flashSaleProduct.getFlashSalePrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));
        
        FlashSaleOrderEntity flashSaleOrder = new FlashSaleOrderEntity();
        flashSaleOrder.setFlashSale(flashSaleProduct.getFlashSale());
        flashSaleOrder.setFlashSaleProduct(flashSaleProduct);
        flashSaleOrder.setUser(user);
        flashSaleOrder.setQuantity(request.getQuantity());
        flashSaleOrder.setUnitPrice(flashSaleProduct.getFlashSalePrice()); // unitPrice field instead of flashSalePrice
        flashSaleOrder.setTotalAmount(totalAmount);
        // status field removed - not in FlashSaleOrderEntity
        
        // Note: order_id will be set later when actual order is created
        // For now, we create the flash sale order without order_id
        flashSaleOrder = flashSaleOrderRepository.save(flashSaleOrder);
        
        // 10. Return response
        FlashSalePurchaseResponse response = new FlashSalePurchaseResponse();
        response.setSuccess(true);
        response.setMessage("Đặt hàng flash sale thành công");
        response.setFlashSaleOrderId(flashSaleOrder.getFlashSaleOrderId());
        response.setFlashSaleProductId(flashSaleProduct.getFlashSaleProductId());
        response.setProductVariantId(flashSaleProduct.getProductVariant().getProductVariantId());
        response.setQuantity(request.getQuantity());
        response.setFlashSalePrice(flashSaleProduct.getFlashSalePrice());
        response.setTotalAmount(totalAmount);
        
        logger.info("Flash sale purchase successful: flashSaleOrderId={}, userId={}, amount={}", 
                flashSaleOrder.getFlashSaleOrderId(), user.getUserId(), totalAmount);
        
        return response;
    }
    
    // ============================================
    // SCHEDULED OPERATIONS
    // ============================================
    
    @Override
    public void updateFlashSaleStatuses() {
        logger.info("Updating flash sale statuses");
        
        LocalDateTime now = LocalDateTime.now();
        List<FlashSaleEntity> flashSales = flashSaleRepository.findByIsEnabledTrue();
        
        for (FlashSaleEntity flashSale : flashSales) {
            FlashSaleStatus oldStatus = flashSale.getStatus();
            FlashSaleStatus newStatus = determineStatus(flashSale, now);
            
            if (oldStatus != newStatus) {
                flashSale.setStatus(newStatus);
                flashSaleRepository.save(flashSale);
                logger.info("Flash sale {} status changed: {} -> {}", 
                        flashSale.getFlashSaleId(), oldStatus, newStatus);
            }
        }
    }
    
    private FlashSaleStatus determineStatus(FlashSaleEntity flashSale, LocalDateTime now) {
        if (now.isBefore(flashSale.getStartTime())) {
            return FlashSaleStatus.UPCOMING;
        } else if (now.isAfter(flashSale.getEndTime())) {
            return FlashSaleStatus.ENDED;
        } else {
            // Check if all products are sold out
            List<FlashSaleProductEntity> products = flashSaleProductRepository
                    .findByFlashSale_FlashSaleId(flashSale.getFlashSaleId());
            
            boolean allSoldOut = products.stream()
                    .filter(FlashSaleProductEntity::getIsActive)
                    .allMatch(FlashSaleProductEntity::isSoldOut);
            
            if (allSoldOut && !products.isEmpty()) {
                return FlashSaleStatus.SOLD_OUT;
            }
            
            return FlashSaleStatus.ACTIVE;
        }
    }
    
    // ============================================
    // HELPER METHODS - DTO CONVERSION
    // ============================================
    
    private FlashSaleDTO convertToDTO(FlashSaleEntity entity) {
        FlashSaleDTO dto = new FlashSaleDTO();
        dto.setFlashSaleId(entity.getFlashSaleId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setStatus(entity.getStatus());
        dto.setBannerImage(entity.getBannerImage());
        dto.setIsEnabled(entity.getIsEnabled());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        // Calculate statistics
        Long productCount = flashSaleProductRepository.countByFlashSaleId(entity.getFlashSaleId());
        Long totalSold = flashSaleOrderRepository.sumQuantityByFlashSaleId(entity.getFlashSaleId());
        
        dto.setProductCount(productCount != null ? productCount.intValue() : 0);
        dto.setTotalSoldQuantity(totalSold != null ? totalSold.intValue() : 0);
        
        return dto;
    }
    
    private FlashSaleProductDTO convertToProductDTO(FlashSaleProductEntity entity) {
        FlashSaleProductDTO dto = new FlashSaleProductDTO();
        dto.setFlashSaleProductId(entity.getFlashSaleProductId());
        dto.setFlashSaleId(entity.getFlashSale().getFlashSaleId());
        dto.setFlashSaleName(entity.getFlashSale().getName());
        dto.setFlashSaleStatus(entity.getFlashSale().getStatus());
        
        // Product variant info
        ProductVariantEntity variant = entity.getProductVariant();
        dto.setProductVariantId(variant.getProductVariantId());
        dto.setProductId(variant.getProduct().getProductId());
        dto.setProductName(variant.getProduct().getName());
        dto.setProductImage(variant.getImageName());
        dto.setColorId(variant.getColor().getColorId());
        dto.setColorName(variant.getColor().getColorName());
        dto.setSizeId(variant.getSize().getSizeId());
        dto.setSizeName(variant.getSize().getSizeName());
        
        // Price info
        dto.setOriginalPrice(entity.getOriginalPrice());
        dto.setFlashSalePrice(entity.getFlashSalePrice());
        dto.setDiscountPercent(entity.getDiscountPercent());
        
        // Quantity info
        dto.setTotalQuantity(entity.getTotalQuantity());
        dto.setRemainingQuantity(entity.getRemainingQuantity());
        dto.setSoldQuantity(entity.getSoldQuantity());
        dto.setMaxQuantityPerUser(entity.getMaxQuantityPerUser());
        
        // Status
        // displayOrder field removed - not in 3NF schema
        dto.setIsActive(entity.getIsActive());
        dto.setIsSoldOut(entity.isSoldOut());
        dto.setIsAvailable(entity.isAvailable());
        dto.setSoldPercentage(entity.getSoldPercentage());
        
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        
        return dto;
    }
}
