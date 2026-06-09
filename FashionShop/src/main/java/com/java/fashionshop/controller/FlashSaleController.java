package com.java.fashionshop.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.fashionshop.dto.FlashSaleDTO;
import com.java.fashionshop.dto.FlashSaleProductDTO;
import com.java.fashionshop.services.FlashSaleService;

/**
 * Public Flash Sale Controller
 * Handles public endpoints for viewing flash sales
 */
@RestController
@RequestMapping("/api/public/flash-sales")
@CrossOrigin(origins = "http://localhost:5173")
public class FlashSaleController {
    
    private static final Logger logger = LoggerFactory.getLogger(FlashSaleController.class);
    
    @Autowired
    private FlashSaleService flashSaleService;
    
    /**
     * Get all active flash sales
     * @return List of active flash sales
     */
    @GetMapping("/active")
    public ResponseEntity<List<FlashSaleDTO>> getActiveFlashSales() {
        logger.info("GET /api/public/flash-sales/active");
        List<FlashSaleDTO> flashSales = flashSaleService.getActiveFlashSales();
        return ResponseEntity.ok(flashSales);
    }
    
    /**
     * Get flash sale by ID
     * @param id Flash sale ID
     * @return Flash sale details
     */
    @GetMapping("/{id}")
    public ResponseEntity<FlashSaleDTO> getFlashSaleById(@PathVariable Integer id) {
        logger.info("GET /api/public/flash-sales/{}", id);
        FlashSaleDTO flashSale = flashSaleService.getFlashSaleById(id);
        return ResponseEntity.ok(flashSale);
    }
    
    /**
     * Get products in flash sale
     * @param id Flash sale ID
     * @return List of flash sale products
     */
    @GetMapping("/{id}/products")
    public ResponseEntity<List<FlashSaleProductDTO>> getFlashSaleProducts(@PathVariable Integer id) {
        logger.info("GET /api/public/flash-sales/{}/products", id);
        List<FlashSaleProductDTO> products = flashSaleService.getFlashSaleProducts(id);
        return ResponseEntity.ok(products);
    }
    
    /**
     * Get flash sale product by ID
     * @param productId Flash sale product ID
     * @return Flash sale product details
     */
    @GetMapping("/products/{productId}")
    public ResponseEntity<FlashSaleProductDTO> getFlashSaleProductById(@PathVariable Integer productId) {
        logger.info("GET /api/public/flash-sales/products/{}", productId);
        FlashSaleProductDTO product = flashSaleService.getFlashSaleProductById(productId);
        return ResponseEntity.ok(product);
    }
}
