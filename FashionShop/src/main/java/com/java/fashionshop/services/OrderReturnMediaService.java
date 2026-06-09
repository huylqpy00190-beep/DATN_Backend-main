package com.java.fashionshop.services;

import com.java.fashionshop.dto.CreateOrderReturnMediaRequest;
import com.java.fashionshop.dto.OrderReturnMediaDTO;
import com.java.fashionshop.entity.OrderReturnMediaEntity;
import com.java.fashionshop.entity.OrderReturnEntity;
import com.java.fashionshop.exception.ApiException;
import com.java.fashionshop.jpa.JpaOrderReturnEntity;
import com.java.fashionshop.repository.OrderReturnMediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service cho Order Return Media
 * Quản lý ảnh/video yêu cầu trả hàng
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderReturnMediaService {
    
    private final OrderReturnMediaRepository orderReturnMediaRepository;
    private final JpaOrderReturnEntity orderReturnRequestRepository;
    
    /**
     * Tạo order return media
     */
    @Transactional
    public OrderReturnMediaDTO createOrderReturnMedia(CreateOrderReturnMediaRequest request) {
        OrderReturnEntity returnRequest = orderReturnRequestRepository.findById(request.getReturnId())
            .orElseThrow(() -> ApiException.notFound("Order return request không tồn tại"));
        
        OrderReturnMediaEntity entity = OrderReturnMediaEntity.builder()
            .returnRequest(returnRequest)
            .mediaUrl(request.getMediaUrl())
            .mediaType(request.getMediaType())
            .fileSize(request.getFileSize())
            .build();
        
        OrderReturnMediaEntity saved = orderReturnMediaRepository.save(entity);
        log.info("Created order return media: {} - {}", request.getReturnId(), request.getMediaType());
        
        return convertToDTO(saved);
    }
    
    /**
     * Tạo nhiều order return media
     */
    @Transactional
    public List<OrderReturnMediaDTO> createMultipleOrderReturnMedia(List<CreateOrderReturnMediaRequest> requests) {
        return requests.stream()
            .map(this::createOrderReturnMedia)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy tất cả media của return request
     */
    @Transactional(readOnly = true)
    public List<OrderReturnMediaDTO> getMediaByReturnRequest(Integer returnId) {
        return orderReturnMediaRepository.findByReturnRequest_ReturnIdOrderByUploadedAtDesc(returnId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Lấy media theo type
     */
    @Transactional(readOnly = true)
    public List<OrderReturnMediaDTO> getMediaByReturnRequestAndType(Integer returnId, String mediaType) {
        return orderReturnMediaRepository.findByReturnRequest_ReturnIdAndMediaType(returnId, mediaType)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Đếm số lượng media
     */
    @Transactional(readOnly = true)
    public Long countMediaByReturnRequest(Integer returnId) {
        return orderReturnMediaRepository.countByReturnRequest_ReturnId(returnId);
    }
    
    /**
     * Tính tổng kích thước file
     */
    @Transactional(readOnly = true)
    public Long sumFileSizeByReturnRequest(Integer returnId) {
        return orderReturnMediaRepository.sumFileSizeByReturnId(returnId);
    }
    
    /**
     * Xóa media
     */
    @Transactional
    public void deleteMedia(Integer mediaId) {
        OrderReturnMediaEntity entity = orderReturnMediaRepository.findById(mediaId)
            .orElseThrow(() -> ApiException.notFound("Order return media không tồn tại"));
        
        orderReturnMediaRepository.delete(entity);
        log.info("Deleted order return media {}", mediaId);
    }
    
    /**
     * Xóa tất cả media của return request
     */
    @Transactional
    public void deleteAllMediaByReturnRequest(Integer returnId) {
        orderReturnMediaRepository.deleteByReturnRequest_ReturnId(returnId);
        log.info("Deleted all media for return request {}", returnId);
    }
    
    /**
     * Convert Entity to DTO
     */
    private OrderReturnMediaDTO convertToDTO(OrderReturnMediaEntity entity) {
        return OrderReturnMediaDTO.builder()
            .mediaId(entity.getMediaId())
            .returnId(entity.getReturnRequest().getReturnId())
            .mediaUrl(entity.getMediaUrl())
            .mediaType(entity.getMediaType())
            .fileSize(entity.getFileSize())
            .uploadedAt(entity.getUploadedAt())
            .build();
    }
}
