package com.java.fashionshop.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.java.fashionshop.services.FlashSaleService;

/**
 * Flash Sale Scheduler
 * Automatically updates flash sale statuses based on time
 */
@Component
public class FlashSaleScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(FlashSaleScheduler.class);
    
    @Autowired
    private FlashSaleService flashSaleService;
    
    /**
     * Update flash sale statuses every minute
     * Checks if flash sales should transition between UPCOMING -> ACTIVE -> ENDED
     */
    @Scheduled(fixedRate = 60000) // Run every 60 seconds
    public void updateFlashSaleStatuses() {
        try {
            logger.debug("Running scheduled flash sale status update");
            flashSaleService.updateFlashSaleStatuses();
        } catch (Exception e) {
            logger.error("Error updating flash sale statuses", e);
        }
    }
}
