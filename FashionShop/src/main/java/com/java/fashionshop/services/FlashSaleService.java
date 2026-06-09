package com.java.fashionshop.services;

import java.util.List;

import com.java.fashionshop.dto.CreateFlashSaleProductRequest;
import com.java.fashionshop.dto.CreateFlashSaleRequest;
import com.java.fashionshop.dto.FlashSaleDTO;
import com.java.fashionshop.dto.FlashSaleProductDTO;
import com.java.fashionshop.dto.FlashSalePurchaseRequest;
import com.java.fashionshop.dto.FlashSalePurchaseResponse;

public interface FlashSaleService {
    
    // ============================================
    // ADMIN OPERATIONS
    // ============================================
    
    /**
     * Create new flash sale campaign
     * @param request Flash sale creation request
     * @return Created flash sale DTO
     */
    FlashSaleDTO createFlashSale(CreateFlashSaleRequest request);
    
    /**
     * Update existing flash sale campaign
     * @param id Flash sale ID
     * @param request Flash sale update request
     * @return Updated flash sale DTO
     */
    FlashSaleDTO updateFlashSale(Integer id, CreateFlashSaleRequest request);
    
    /**
     * Delete flash sale campaign
     * @param id Flash sale ID
     */
    void deleteFlashSale(Integer id);
    
    /**
     * Enable flash sale campaign
     * @param id Flash sale ID
     */
    void enableFlashSale(Integer id);
    
    /**
     * Disable flash sale campaign
     * @param id Flash sale ID
     */
    void disableFlashSale(Integer id);
    
    /**
     * Add product to flash sale
     * @param flashSaleId Flash sale ID
     * @param request Product addition request
     * @return Created flash sale product DTO
     */
    FlashSaleProductDTO addProductToFlashSale(Integer flashSaleId, CreateFlashSaleProductRequest request);
    
    /**
     * Update flash sale product
     * @param flashSaleProductId Flash sale product ID
     * @param request Product update request
     * @return Updated flash sale product DTO
     */
    FlashSaleProductDTO updateFlashSaleProduct(Integer flashSaleProductId, CreateFlashSaleProductRequest request);
    
    /**
     * Remove product from flash sale
     * @param flashSaleProductId Flash sale product ID
     */
    void removeProductFromFlashSale(Integer flashSaleProductId);
    
    /**
     * Get all flash sales (admin view)
     * @return List of all flash sales
     */
    List<FlashSaleDTO> getAllFlashSales();
    
    // ============================================
    // PUBLIC OPERATIONS
    // ============================================
    
    /**
     * Get active flash sales
     * @return List of active flash sales
     */
    List<FlashSaleDTO> getActiveFlashSales();
    
    /**
     * Get flash sale by ID
     * @param id Flash sale ID
     * @return Flash sale DTO
     */
    FlashSaleDTO getFlashSaleById(Integer id);
    
    /**
     * Get products in flash sale
     * @param flashSaleId Flash sale ID
     * @return List of flash sale products
     */
    List<FlashSaleProductDTO> getFlashSaleProducts(Integer flashSaleId);
    
    /**
     * Get flash sale product by ID
     * @param id Flash sale product ID
     * @return Flash sale product DTO
     */
    FlashSaleProductDTO getFlashSaleProductById(Integer id);
    
    // ============================================
    // USER PURCHASE OPERATIONS
    // ============================================
    
    /**
     * Purchase flash sale product (with oversell protection)
     * @param request Purchase request
     * @return Purchase response with order details
     */
    FlashSalePurchaseResponse purchaseFlashSaleProduct(FlashSalePurchaseRequest request);
    
    // ============================================
    // SCHEDULED OPERATIONS
    // ============================================
    
    /**
     * Update flash sale statuses based on current time
     * Called by scheduled task
     */
    void updateFlashSaleStatuses();
}
