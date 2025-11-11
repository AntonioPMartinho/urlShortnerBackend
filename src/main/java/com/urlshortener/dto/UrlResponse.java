package com.urlshortener.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UrlResponse {
    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;
    private String customAlias;
    private Long clickCount;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
