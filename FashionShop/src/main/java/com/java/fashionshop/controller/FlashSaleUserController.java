package com.java.fashionshop.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.java.fashionshop.dto.FlashSalePurchaseRequest;
import com.java.fashionshop.dto.FlashSalePurchaseResponse;
import com.java.fashionshop.services.FlashSaleService;

import jakarta.validation.Valid;

/**
 * User Flash Sale Controller
 * Handles user operations for purchasing flash sale products
 * Requires USER role
 */
@RestController
@RequestMapping("/api/user/flash-sales")
@CrossOrigin(origins = "http://localhost:5173")
@PreAuthorize("hasRole('USER')")
public class FlashSaleUserController {
    
    private static final Logger logger = LoggerFactory.getLogger(FlashSaleUserController.class);
    
    @Autowired
    private FlashSaleService flashSaleService;
    
    /**
     * Purchase flash sale product
     * @param request Purchase request with flash sale product ID and quantity
     * @return Purchase response with order details
     */
    @PostMapping("/purchase")
    public ResponseEntity<FlashSalePurchaseResponse> purchaseFlashSaleProduct(
            @Valid @RequestBody FlashSalePurchaseRequest request) {
        logger.info("POST /api/user/flash-sales/purchase - productId: {}, quantity: {}", 
                request.getFlashSaleProductId(), request.getQuantity());
        
        FlashSalePurchaseResponse response = flashSaleService.purchaseFlashSaleProduct(request);
        return ResponseEntity.ok(response);
    }
}
