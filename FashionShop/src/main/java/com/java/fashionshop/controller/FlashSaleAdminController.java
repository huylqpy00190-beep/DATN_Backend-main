package com.java.fashionshop.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.fashionshop.dto.CreateFlashSaleProductRequest;
import com.java.fashionshop.dto.CreateFlashSaleRequest;
import com.java.fashionshop.dto.FlashSaleDTO;
import com.java.fashionshop.dto.FlashSaleProductDTO;
import com.java.fashionshop.services.FlashSaleService;

import jakarta.validation.Valid;

/**
 * Admin Flash Sale Controller
 * Handles admin operations for managing flash sales
 * Requires SUPER_ADMIN or ADMIN role
 */
@RestController
@RequestMapping("/api/admin/flash-sales")
@CrossOrigin(origins = "http://localhost:5173")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
public class FlashSaleAdminController {
    
    private static final Logger logger = LoggerFactory.getLogger(FlashSaleAdminController.class);
    
    @Autowired
    private FlashSaleService flashSaleService;
    
    // ============================================
    // FLASH SALE MANAGEMENT
    // ============================================
    
    /**
     * Get all flash sales (admin view)
     * @return List of all flash sales
     */
    @GetMapping
    public ResponseEntity<List<FlashSaleDTO>> getAllFlashSales() {
        logger.info("GET /api/admin/flash-sales");
        List<FlashSaleDTO> flashSales = flashSaleService.getAllFlashSales();
        return ResponseEntity.ok(flashSales);
    }
    
    /**
     * Get flash sale by ID
     * @param id Flash sale ID
     * @return Flash sale details
     */
    @GetMapping("/{id}")
    public ResponseEntity<FlashSaleDTO> getFlashSaleById(@PathVariable Integer id) {
        logger.info("GET /api/admin/flash-sales/{}", id);
        FlashSaleDTO flashSale = flashSaleService.getFlashSaleById(id);
        return ResponseEntity.ok(flashSale);
    }
    
    /**
     * Create new flash sale
     * @param request Flash sale creation request
     * @return Created flash sale
     */
    @PostMapping
    public ResponseEntity<FlashSaleDTO> createFlashSale(@Valid @RequestBody CreateFlashSaleRequest request) {
        logger.info("POST /api/admin/flash-sales - name: {}", request.getName());
        FlashSaleDTO flashSale = flashSaleService.createFlashSale(request);
        return ResponseEntity.ok(flashSale);
    }
    
    /**
     * Update flash sale
     * @param id Flash sale ID
     * @param request Flash sale update request
     * @return Updated flash sale
     */
    @PutMapping("/{id}")
    public ResponseEntity<FlashSaleDTO> updateFlashSale(
            @PathVariable Integer id,
            @Valid @RequestBody CreateFlashSaleRequest request) {
        logger.info("PUT /api/admin/flash-sales/{}", id);
        FlashSaleDTO flashSale = flashSaleService.updateFlashSale(id, request);
        return ResponseEntity.ok(flashSale);
    }
    
    /**
     * Delete flash sale
     * @param id Flash sale ID
     * @return No content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteFlashSale(@PathVariable Integer id) {
        logger.info("DELETE /api/admin/flash-sales/{}", id);
        flashSaleService.deleteFlashSale(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Enable flash sale
     * @param id Flash sale ID
     * @return Success message
     */
    @PatchMapping("/{id}/enable")
    public ResponseEntity<String> enableFlashSale(@PathVariable Integer id) {
        logger.info("PATCH /api/admin/flash-sales/{}/enable", id);
        flashSaleService.enableFlashSale(id);
        return ResponseEntity.ok("Flash sale enabled successfully");
    }
    
    /**
     * Disable flash sale
     * @param id Flash sale ID
     * @return Success message
     */
    @PatchMapping("/{id}/disable")
    public ResponseEntity<String> disableFlashSale(@PathVariable Integer id) {
        logger.info("PATCH /api/admin/flash-sales/{}/disable", id);
        flashSaleService.disableFlashSale(id);
        return ResponseEntity.ok("Flash sale disabled successfully");
    }
    
    // ============================================
    // FLASH SALE PRODUCT MANAGEMENT
    // ============================================
    
    /**
     * Get products in flash sale
     * @param id Flash sale ID
     * @return List of flash sale products
     */
    @GetMapping("/{id}/products")
    public ResponseEntity<List<FlashSaleProductDTO>> getFlashSaleProducts(@PathVariable Integer id) {
        logger.info("GET /api/admin/flash-sales/{}/products", id);
        List<FlashSaleProductDTO> products = flashSaleService.getFlashSaleProducts(id);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Add product to flash sale
     * @param id Flash sale ID
     * @param request Product addition request
     * @return Created flash sale product
     */
    @PostMapping("/{id}/products")
    public ResponseEntity<FlashSaleProductDTO> addProductToFlashSale(
            @PathVariable Integer id,
            @Valid @RequestBody CreateFlashSaleProductRequest request) {
        logger.info("POST /api/admin/flash-sales/{}/products - variantId: {}", id, request.getProductVariantId());
        FlashSaleProductDTO product = flashSaleService.addProductToFlashSale(id, request);
        return ResponseEntity.ok(product);
    }
    
    /**
     * Update flash sale product
     * @param id Flash sale ID
     * @param productId Flash sale product ID
     * @param request Product update request
     * @return Updated flash sale product
     */
    @PutMapping("/{id}/products/{productId}")
    public ResponseEntity<FlashSaleProductDTO> updateFlashSaleProduct(
            @PathVariable Integer id,
            @PathVariable Integer productId,
            @Valid @RequestBody CreateFlashSaleProductRequest request) {
        logger.info("PUT /api/admin/flash-sales/{}/products/{}", id, productId);
        FlashSaleProductDTO product = flashSaleService.updateFlashSaleProduct(productId, request);
        return ResponseEntity.ok(product);
    }
    
    /**
     * Remove product from flash sale
     * @param id Flash sale ID
     * @param productId Flash sale product ID
     * @return No content
     */
    @DeleteMapping("/{id}/products/{productId}")
    public ResponseEntity<Void> removeProductFromFlashSale(
            @PathVariable Integer id,
            @PathVariable Integer productId) {
        logger.info("DELETE /api/admin/flash-sales/{}/products/{}", id, productId);
        flashSaleService.removeProductFromFlashSale(productId);
        return ResponseEntity.noContent().build();
    }
}
