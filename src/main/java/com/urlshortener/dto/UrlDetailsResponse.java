package com.urlshortener.dto;

import com.urlshortener.model.Click;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UrlDetailsResponse {
    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private String customAlias;
    private Long clickCount;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private List<ClickResponse> clicks;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClickResponse {
        private Long id;
        private LocalDateTime timestamp;
        private String ipAddress;
        private String userAgent;
        private String referrer;
        private String country;
        private String city;
    }
}
