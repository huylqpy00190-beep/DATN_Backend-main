package com.java.fashionshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * PayOS Configuration
 * Cấu hình kết nối với PayOS payment gateway
 */
@Configuration
public class PayOSConfig {

    @Value("${payos.client.id}")
    private String clientId;

    @Value("${payos.api.key}")
    private String apiKey;

    @Value("${payos.checksum.key}")
    private String checksumKey;

    @Bean
    public WebClient payOSWebClient() {
        return WebClient.builder()
                .baseUrl("https://api-merchant.payos.vn")
                .defaultHeader("x-client-id", clientId)
                .defaultHeader("x-api-key", apiKey)
                .build();
    }

    public String getClientId() {
        return clientId;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getChecksumKey() {
        return checksumKey;
    }
}
