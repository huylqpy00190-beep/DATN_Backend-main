package com.java.fashionshop.services;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.java.fashionshop.config.PayOSConfig;
import com.java.fashionshop.dto.PayOSPaymentRequest;
import com.java.fashionshop.dto.PayOSPaymentResponse;
import com.java.fashionshop.entity.OrderEntity;
import com.java.fashionshop.enums.PaymentStatus;
import com.java.fashionshop.exception.ResourceNotFoundException;
import com.java.fashionshop.jpa.JpaOrder;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PayOSService {

    @Autowired
    private WebClient payOSWebClient;

    @Autowired
    private PayOSConfig payOSConfig;

    @Autowired
    private JpaOrder jpaOrder;

    @Value("${payos.return.url}")
    private String defaultReturnUrl;

    @Value("${payos.cancel.url}")
    private String defaultCancelUrl;

    /**
     * Tạo payment link với PayOS
     */
    public PayOSPaymentResponse createPaymentLink(PayOSPaymentRequest request) {
        try {
            // Lấy thông tin order
            OrderEntity order = jpaOrder.findById(request.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            // Tạo order code unique
            long orderCode = System.currentTimeMillis();
            int amount = order.getFinalAmount().intValue();
            // PayOS yêu cầu description tối đa 25 ký tự
            String description = request.getDescription() != null ? request.getDescription() : 
                                "Don hang " + order.getOrderId();
            String returnUrl = request.getReturnUrl() != null ? request.getReturnUrl() : defaultReturnUrl;
            String cancelUrl = request.getCancelUrl() != null ? request.getCancelUrl() : defaultCancelUrl;

            // Tạo payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderCode", orderCode);
            payload.put("amount", amount);
            payload.put("description", description);
            payload.put("returnUrl", returnUrl);
            payload.put("cancelUrl", cancelUrl);

            // Tạo items
            List<Map<String, Object>> items = new ArrayList<>();
            Map<String, Object> item = new HashMap<>();
            item.put("name", "Đơn hàng #" + order.getOrderNumber());
            item.put("quantity", 1);
            item.put("price", amount);
            items.add(item);
            payload.put("items", items);

            // Tạo signature
            String signature = createSignature(orderCode, amount, description, cancelUrl, returnUrl);
            payload.put("signature", signature);

            log.info("PayOS API Request - OrderCode: {}, Amount: {}, Signature: {}", orderCode, amount, signature);
            log.info("PayOS API Request Payload: {}", payload);

            // Gọi API PayOS với headers đúng format
            @SuppressWarnings("unchecked")
            Map<String, Object> response = payOSWebClient.post()
                    .uri("/v2/payment-requests")
                    .header("x-client-id", payOSConfig.getClientId())
                    .header("x-api-key", payOSConfig.getApiKey())
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            log.info("PayOS API Response: {}", response);

            // Lưu txnRef vào order
            order.setTxnRef(String.valueOf(orderCode));
            jpaOrder.save(order);

            log.info("Created PayOS payment link for order: {}", order.getOrderNumber());

            // Kiểm tra error code từ PayOS
            if (response != null) {
                String code = String.valueOf(response.get("code"));
                String desc = (String) response.get("desc");
                
                // Nếu có lỗi từ PayOS API
                if (!"00".equals(code) && response.get("data") == null) {
                    log.error("PayOS API Error - Code: {}, Desc: {}", code, desc);
                    throw new RuntimeException("PayOS API Error: " + desc + " (Code: " + code + ")");
                }
            }

            // Parse response
            if (response != null && response.get("data") != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                
                PayOSPaymentResponse paymentResponse = new PayOSPaymentResponse();
                paymentResponse.setCheckoutUrl((String) data.get("checkoutUrl"));
                paymentResponse.setPaymentLinkId((String) data.get("paymentLinkId"));
                paymentResponse.setOrderCode(String.valueOf(orderCode));
                paymentResponse.setQrCode((String) data.get("qrCode"));

                return paymentResponse;
            } else {
                log.error("Invalid PayOS response structure. Response: {}", response);
                throw new RuntimeException("Invalid response from PayOS");
            }

        } catch (Exception e) {
            log.error("Error creating PayOS payment link: ", e);
            throw new RuntimeException("Không thể tạo link thanh toán: " + e.getMessage());
        }
    }

    /**
     * Tạo chữ ký HMAC SHA256 theo đúng format PayOS
     */
    private String createSignature(long orderCode, int amount, String description, 
                                   String cancelUrl, String returnUrl) {
        try {
            // Theo PayOS docs: Sort params theo alphabet và join với &
            // Format: key1=value1&key2=value2
            Map<String, String> params = new TreeMap<>(); // TreeMap tự động sort theo key
            params.put("amount", String.valueOf(amount));
            params.put("cancelUrl", cancelUrl);
            params.put("description", description);
            params.put("orderCode", String.valueOf(orderCode));
            params.put("returnUrl", returnUrl);
            
            // Join params
            StringBuilder dataBuilder = new StringBuilder();
            boolean first = true;
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (!first) {
                    dataBuilder.append("&");
                }
                dataBuilder.append(entry.getKey()).append("=").append(entry.getValue());
                first = false;
            }
            String data = dataBuilder.toString();
            
            log.info("Signature data string: {}", data);

            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    payOSConfig.getChecksumKey().getBytes(StandardCharsets.UTF_8), 
                    "HmacSHA256"
            );
            hmac.init(secretKey);
            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            
            String signature = Hex.encodeHexString(hash);
            log.info("Generated signature: {}", signature);
            
            return signature;
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Error creating signature: ", e);
            throw new RuntimeException("Không thể tạo chữ ký");
        }
    }

    /**
     * Xác minh webhook từ PayOS
     */
    public boolean verifyWebhookData(Map<String, Object> webhookData) {
        try {
            String receivedSignature = (String) webhookData.get("signature");
            if (receivedSignature == null) return false;

            // Tạo lại signature để verify
            webhookData.remove("signature");
            String data = sortAndJoinParams(webhookData);
            
            Mac hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(
                    payOSConfig.getChecksumKey().getBytes(StandardCharsets.UTF_8), 
                    "HmacSHA256"
            );
            hmac.init(secretKey);
            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            String calculatedSignature = Hex.encodeHexString(hash);

            return calculatedSignature.equals(receivedSignature);
        } catch (Exception e) {
            log.error("Error verifying webhook: ", e);
            return false;
        }
    }

    private String sortAndJoinParams(Map<String, Object> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            sb.append(key).append("=").append(params.get(key));
            if (i < keys.size() - 1) {
                sb.append("&");
            }
        }
        return sb.toString();
    }

    /**
     * Xử lý kết quả thanh toán thành công
     */
    public void handlePaymentSuccess(String orderCode) {
        try {
            OrderEntity order = jpaOrder.findByTxnRef(orderCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            order.setPaymentStatus(PaymentStatus.PAID);
            jpaOrder.save(order);

            log.info("Payment success for order: {}", order.getOrderNumber());
        } catch (Exception e) {
            log.error("Error handling payment success: ", e);
            throw new RuntimeException("Lỗi xử lý thanh toán thành công");
        }
    }

    /**
     * Xử lý thanh toán thất bại
     */
    public void handlePaymentFailure(String orderCode) {
        try {
            OrderEntity order = jpaOrder.findByTxnRef(orderCode)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

            order.setPaymentStatus(PaymentStatus.FAILED);
            jpaOrder.save(order);

            log.info("Payment failed for order: {}", order.getOrderNumber());
        } catch (Exception e) {
            log.error("Error handling payment failure: ", e);
            throw new RuntimeException("Lỗi xử lý thanh toán thất bại");
        }
    }

    /**
     * Hủy payment link
     */
    public void cancelPaymentLink(long orderCode, String reason) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("cancellationReason", reason);

            payOSWebClient.post()
                    .uri("/v2/payment-requests/" + orderCode + "/cancel")
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            log.info("Cancelled PayOS payment link: {}", orderCode);
        } catch (Exception e) {
            log.error("Error cancelling PayOS payment link: ", e);
            throw new RuntimeException("Không thể hủy link thanh toán");
        }
    }

    /**
     * Lấy thông tin payment từ PayOS
     */
    public Map<String, Object> getPaymentInfo(long orderCode) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = payOSWebClient.get()
                    .uri("/v2/payment-requests/" + orderCode)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            return response;
        } catch (Exception e) {
            log.error("Error getting PayOS payment info: ", e);
            throw new RuntimeException("Không thể lấy thông tin thanh toán");
        }
    }
}
