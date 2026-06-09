package com.java.fashionshop.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.java.fashionshop.dto.CartDTO;
import com.java.fashionshop.dto.CartDetailDTO;
import com.java.fashionshop.entity.CartItemEntity;
import com.java.fashionshop.entity.ProductVariantEntity;
import com.java.fashionshop.jpa.JpaCartDetail;
import com.java.fashionshop.jpa.JpaProductVariant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.java.fashionshop.entity.CartEntity;
import com.java.fashionshop.entity.UserEntity;
import com.java.fashionshop.jpa.JpaCart;
@Service
public class CartService {
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    @Autowired
    private JpaCart cartRepository;
    @Autowired
    private JpaCartDetail cartDetailRepository;
    @Autowired
    private JpaProductVariant productVariantRepository;
    @Autowired
    private UserService userService;

    public CartEntity save(CartEntity cart) {
        return cartRepository.save(cart);
    }

    private UserEntity getAuthenticatedUser() {
        return userService.getCurrentAuthenticatedUser()
                .orElseThrow(() -> {
                    logger.error("No authenticated user found in security context");
                    return new RuntimeException("Unauthorized");
                });
    }

    public CartDTO getCartByUserId() {
        UserEntity user = getAuthenticatedUser();
        Integer userId = user.getUserId();
        logger.debug("Attempting to fetch cart for userId: {}", userId);
        CartEntity cart = cartRepository.findDetailedCartByUserId(userId)
                .orElseGet(() -> {
                    logger.info("Creating new cart for userId: {}", userId);
                    return createCartForUser(user);
                });

        List<CartDetailDTO> detailDTOs = cart.getCartItems().stream()
                .map(item -> {
                    // Lấy ảnh chính từ variant_images, nếu không có thì dùng imageUrl
                    String imageUrl = item.getProductVariant().getImageUrl();
                    
                    // Ưu tiên lấy ảnh từ variant_images (ảnh đầu tiên hoặc is_primary=true)
                    if (item.getProductVariant().getVariantImages() != null && 
                        !item.getProductVariant().getVariantImages().isEmpty()) {
                        imageUrl = item.getProductVariant().getVariantImages().stream()
                                .filter(vi -> vi.getIsPrimary() != null && vi.getIsPrimary())
                                .findFirst()
                                .or(() -> item.getProductVariant().getVariantImages().stream().findFirst())
                                .map(vi -> vi.getImageUrl())
                                .orElse(imageUrl);
                    }
                    
                    return new CartDetailDTO(
                            item.getCartItemId(),
                            item.getProductVariant().getProductVariantId(),
                            item.getProductVariant().getProduct().getStatus(),
                            item.getProductVariant().getProduct().getCategory().getStatus(), 
                            item.getQuantity(),
                            item.getProductVariant().getPrice(),
                            item.getProductVariant().getProduct().getProductName(),
                            imageUrl,
                            item.getProductVariant().getSize().getSizeName(),
                            item.getProductVariant().getColor().getColorName(),
                            item.getProductVariant().getStock()
                    );
                })
                .collect(Collectors.toList());

        logger.debug("Returning cart for userId: {} with {} items", userId, detailDTOs.size());
        return new CartDTO(cart.getCartId(), userId, detailDTOs);
    }

    public CartDTO addItemToCart(Integer productVariantId, Integer quantity) {
    UserEntity user = getAuthenticatedUser();
    Integer userId = user.getUserId();

    if (quantity <= 0) {
        logger.error("Invalid quantity: {}", quantity);
        throw new IllegalArgumentException("Quantity must be greater than 0");
    }

    ProductVariantEntity productVariant = productVariantRepository.findById(productVariantId)
            .orElseThrow(() -> {
                logger.error("Product variant not found for productVariantId: {}", productVariantId);
                return new RuntimeException("Product variant not found");
            });

    CartEntity cart = cartRepository.findDetailedCartByUserId(userId)
            .orElseGet(() -> {
                logger.info("Creating new cart for userId: {}", userId);
                return createCartForUser(user);
            });

    Optional<CartItemEntity> existingDetail = cartDetailRepository
            .findByCart_CartIdAndProductVariant_ProductVariantId(cart.getCartId(), productVariantId);

    // ✅ Tính tổng số lượng sau khi cộng dồn
    int totalQuantity = quantity;
    if (existingDetail.isPresent()) {
        totalQuantity += existingDetail.get().getQuantity();
    }

    // ✅ Kiểm tra tồn kho
    if (productVariant.getStock() < totalQuantity) {
        logger.error("Insufficient stock for productVariantId: {}, requested total: {}, available: {}",
                productVariantId, totalQuantity, productVariant.getStock());
        throw new RuntimeException("Số lượng vượt quá tồn kho. Hiện chỉ còn " + productVariant.getStock());
    }

    CartItemEntity detail;
    if (existingDetail.isPresent()) {
        detail = existingDetail.get();
        detail.setQuantity(detail.getQuantity() + quantity);
        logger.debug("Updated quantity for cartItemId: {} to {}", detail.getCartItemId(), detail.getQuantity());
    } else {
        detail = new CartItemEntity();
        detail.setCart(cart);
        detail.setProductVariant(productVariant);
        detail.setQuantity(quantity);
        cart.getCartItems().add(detail);
        logger.debug("Added new item to cart for productVariantId: {}", productVariantId);
    }

    cartDetailRepository.save(detail);
    cartRepository.save(cart);

    return getCartByUserId();
}

    public CartDTO updateCartItem(Integer cartDetailId, Integer quantity) {
        Integer userId = getAuthenticatedUser().getUserId();
        if (quantity <= 0) {
            logger.error("Invalid quantity: {}", quantity);
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        CartItemEntity item = cartDetailRepository.findById(cartDetailId)
                .orElseThrow(() -> {
                    logger.error("Cart item not found for cartItemId: {}", cartDetailId);
                    return new RuntimeException("Cart item not found");
                });

        if (!item.getCart().getUser().getUserId().equals(userId)) {
            logger.error("Unauthorized access to cartItemId: {} by userId: {}", cartDetailId, userId);
            throw new RuntimeException("Unauthorized access to cart");
        }

        ProductVariantEntity productVariant = item.getProductVariant();
        if (productVariant.getStock() < quantity) {
            logger.error("Insufficient stock for productVariantId: {}, requested: {}, available: {}",
                    productVariant.getProductVariantId(), quantity, productVariant.getStock());
            throw new RuntimeException("Insufficient stock");
        }

        item.setQuantity(quantity);
        cartDetailRepository.save(item);
        logger.debug("Updated quantity for cartItemId: {} to {}", cartDetailId, quantity);

        return getCartByUserId();
    }

    public CartDTO removeCartItem(Integer cartDetailId) {
        Integer userId = getAuthenticatedUser().getUserId();
        CartItemEntity detail = cartDetailRepository.findById(cartDetailId)
                .orElseThrow(() -> {
                    logger.error("Cart item not found for cartItemId: {}", cartDetailId);
                    return new RuntimeException("Cart item not found");
                });

        if (!detail.getCart().getUser().getUserId().equals(userId)) {
            logger.error("Unauthorized access to cartDetailId: {} by userId: {}", cartDetailId, userId);
            throw new RuntimeException("Unauthorized access to cart");
        }

        cartDetailRepository.delete(detail);
        logger.debug("Removed cartDetailId: {}", cartDetailId);
        return getCartByUserId();
    }

    public CartDTO clearCart() {
        UserEntity user = getAuthenticatedUser();
        Integer userId = user.getUserId();
        CartEntity cart = cartRepository.findDetailedCartByUserId(userId)
                .orElseGet(() -> {
                    logger.info("Creating new cart for userId: {}", userId);
                    return createCartForUser(user);
                });

        cart.getCartItems().clear();
        cartRepository.save(cart);
        logger.debug("Cleared cart for userId: {}", userId);

        return getCartByUserId();
    }

    private CartEntity createCartForUser(UserEntity user) {
        CartEntity cart = new CartEntity();
        cart.setUser(user);
        cart.setCartItems(new ArrayList<>());
        return cartRepository.save(cart);
    }
    public Integer getCartItemCount() {
        Integer userId = getAuthenticatedUser().getUserId();
        logger.debug("Fetching cart item count for userId: {}", userId);

        Integer itemCount = cartDetailRepository.countItemsByUserId(userId);
        if (itemCount == null) {
            logger.info("No cart details found for userId: {}, returning 0", userId);
            return 0;
        }

        logger.debug("Cart item count for userId: {} is {}", userId, itemCount);
        return itemCount;
    }
}
