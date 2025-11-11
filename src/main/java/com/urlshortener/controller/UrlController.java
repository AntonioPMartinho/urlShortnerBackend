package com.urlshortener.controller;

import com.urlshortener.dto.UrlRequest;
import com.urlshortener.dto.UrlResponse;
import com.urlshortener.model.Click;
import com.urlshortener.service.ClickService;
import com.urlshortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
@Slf4j
public class UrlController {
    
    private final UrlService urlService;
    private final ClickService clickService;
    
    @PostMapping
    public ResponseEntity<UrlResponse> createShortUrl(
            @Valid @RequestBody UrlRequest request,
            Authentication authentication) {
        log.info("Create short URL request from user: {}", authentication.getName());
        UrlResponse response = urlService.createShortUrl(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping
    public ResponseEntity<List<UrlResponse>> getUserUrls(Authentication authentication) {
        log.info("Get URLs request from user: {}", authentication.getName());
        List<UrlResponse> urls = urlService.getUserUrls(authentication.getName());
        return ResponseEntity.ok(urls);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UrlResponse> getUrlById(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Get URL by ID request: {} from user: {}", id, authentication.getName());
        UrlResponse response = urlService.getUrlById(id, authentication.getName());
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUrl(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Delete URL request: {} from user: {}", id, authentication.getName());
        urlService.deleteUrl(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/clicks")
    public ResponseEntity<List<Click>> getUrlClicks(
            @PathVariable Long id,
            Authentication authentication) {
        log.info("Get clicks request for URL: {} from user: {}", id, authentication.getName());
        // Verify ownership by getting the URL first
        urlService.getUrlById(id, authentication.getName());
        List<Click> clicks = clickService.getUrlClicks(id);
        return ResponseEntity.ok(clicks);
    }
    
    @GetMapping("/{id}/clicks/recent")
    public ResponseEntity<List<Click>> getRecentClicks(
            @PathVariable Long id,
            @RequestParam(defaultValue = "7") int days,
            Authentication authentication) {
        log.info("Get recent clicks request for URL: {} (last {} days) from user: {}", 
                id, days, authentication.getName());
        // Verify ownership
        urlService.getUrlById(id, authentication.getName());
        List<Click> clicks = clickService.getRecentClicks(id, days);
        return ResponseEntity.ok(clicks);
    }
}
