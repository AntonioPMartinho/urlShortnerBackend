package com.urlshortener.service;

import com.urlshortener.dto.UrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.exception.ResourceNotFoundException;
import com.urlshortener.exception.UrlAlreadyExistsException;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.model.Url;
import com.urlshortener.model.User;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlService {
    
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;
    
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_CODE_LENGTH = 6;
    private static final SecureRandom random = new SecureRandom();
    
    // Blacklist of suspicious domains
    private static final List<String> BLACKLISTED_DOMAINS = List.of(
            "bit.ly", "tinyurl.com", "goo.gl", // Other shorteners
            "malware.com", "phishing.com" // Example malicious domains
    );
    
    @Transactional
    public UrlResponse createShortUrl(UrlRequest request, String userEmail) {
        log.info("Creating short URL for user: {}", userEmail);
        
        // Validate URL
        validateUrl(request.getOriginalUrl());
        
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        String shortCode;
        
        // Check if custom alias is provided
        if (request.getCustomAlias() != null && !request.getCustomAlias().isEmpty()) {
            if (urlRepository.existsByCustomAlias(request.getCustomAlias())) {
                throw new UrlAlreadyExistsException("Custom alias already in use");
            }
            shortCode = request.getCustomAlias();
        } else {
            // Generate unique short code
            shortCode = generateUniqueShortCode();
        }
        
        Url url = Url.builder()
                .originalUrl(request.getOriginalUrl())
                .shortCode(shortCode)
                .customAlias(request.getCustomAlias())
                .user(user)
                .clickCount(0L)
                .active(true)
                .build();
        
        urlRepository.save(url);
        log.info("Short URL created: {} -> {}", shortCode, request.getOriginalUrl());
        
        return mapToResponse(url);
    }
    
    @Transactional(readOnly = true)
    public List<UrlResponse> getUserUrls(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return urlRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public UrlResponse getUrlById(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Url url = urlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found"));
        
        // Verify ownership
        if (!url.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("URL not found");
        }
        
        return mapToResponse(url);
    }
    
    @Transactional
    public void deleteUrl(Long id, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Url url = urlRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found"));
        
        // Verify ownership
        if (!url.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("URL not found");
        }
        
        urlRepository.delete(url);
        log.info("URL deleted: {} by user: {}", url.getShortCode(), userEmail);
    }
    
    @Transactional
    public String getOriginalUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .or(() -> urlRepository.findByCustomAlias(shortCode))
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        
        if (!url.getActive()) {
            throw new ResourceNotFoundException("Short URL is inactive");
        }
        
        if (url.isExpired()) {
            throw new ResourceNotFoundException("Short URL has expired");
        }
        
        // Increment click count
        url.incrementClickCount();
        urlRepository.save(url);
        
        return url.getOriginalUrl();
    }
    
    private String generateUniqueShortCode() {
        String shortCode;
        int attempts = 0;
        int maxAttempts = 10;
        
        do {
            shortCode = generateRandomString(SHORT_CODE_LENGTH);
            attempts++;
            
            if (attempts > maxAttempts) {
                // If too many collisions, increase length
                shortCode = generateRandomString(SHORT_CODE_LENGTH + 1);
            }
        } while (urlRepository.existsByShortCode(shortCode));
        
        return shortCode;
    }
    
    private String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
    
    private void validateUrl(String url) {
        // Check if URL starts with http:// or https://
        if (!url.matches("^https?://.*")) {
            throw new InvalidUrlException("URL must start with http:// or https://");
        }
        
        // Check URL length
        if (url.length() > 2048) {
            throw new InvalidUrlException("URL is too long");
        }
        
        // Check for blacklisted domains
        String lowerUrl = url.toLowerCase();
        for (String domain : BLACKLISTED_DOMAINS) {
            if (lowerUrl.contains(domain)) {
                throw new InvalidUrlException("This domain is not allowed");
            }
        }
        
        // Additional validation: check for localhost in production
        if (!baseUrl.contains("localhost") && lowerUrl.contains("localhost")) {
            throw new InvalidUrlException("Cannot shorten localhost URLs");
        }
    }
    
    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .id(url.getId())
                .originalUrl(url.getOriginalUrl())
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .customAlias(url.getCustomAlias())
                .clickCount(url.getClickCount())
                .active(url.getActive())
                .createdAt(url.getCreatedAt())
                .expiresAt(url.getExpiresAt())
                .build();
    }
}
