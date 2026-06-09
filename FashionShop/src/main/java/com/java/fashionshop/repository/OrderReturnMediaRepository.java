package com.java.fashionshop.repository;

import com.java.fashionshop.entity.OrderReturnMediaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository cho OrderReturnMediaEntity
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Repository
public interface OrderReturnMediaRepository extends JpaRepository<OrderReturnMediaEntity, Integer> {
    
    /**
     * Tìm tất cả media của một return request
     */
    List<OrderReturnMediaEntity> findByReturnRequest_ReturnIdOrderByUploadedAtDesc(Integer returnId);
    
    /**
     * Tìm media theo type
     */
    List<OrderReturnMediaEntity> findByReturnRequest_ReturnIdAndMediaType(Integer returnId, String mediaType);
    
    /**
     * Đếm số lượng media của một return request
     */
    Long countByReturnRequest_ReturnId(Integer returnId);
    
    /**
     * Đếm số lượng media theo type
     */
    Long countByReturnRequest_ReturnIdAndMediaType(Integer returnId, String mediaType);
    
    /**
     * Xóa tất cả media của một return request
     */
    void deleteByReturnRequest_ReturnId(Integer returnId);
    
    /**
     * Tính tổng kích thước file của một return request
     */
    @Query("SELECT SUM(m.fileSize) FROM OrderReturnMediaEntity m " +
           "WHERE m.returnRequest.returnId = :returnId")
    Long sumFileSizeByReturnId(@Param("returnId") Integer returnId);
}
