package com.urlshortener.controller;

import com.urlshortener.model.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.service.ClickService;
import com.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequiredArgsConstructor
@Slf4j
public class RedirectController {
    
    private final UrlService urlService;
    private final UrlRepository urlRepository;
    private final ClickService clickService;
    
    @GetMapping("/{shortCode}")
    public RedirectView redirect(
            @PathVariable String shortCode,
            HttpServletRequest request) {
        log.info("Redirect request for short code: {}", shortCode);
        
        try {
            // Get original URL
            String originalUrl = urlService.getOriginalUrl(shortCode);
            
            // Record click asynchronously (don't block redirect)
            try {
                Url url = urlRepository.findByShortCode(shortCode)
                        .or(() -> urlRepository.findByCustomAlias(shortCode))
                        .orElse(null);
                
                if (url != null) {
                    clickService.recordClick(url, request);
                }
            } catch (Exception e) {
                log.error("Failed to record click", e);
                // Continue with redirect even if click recording fails
            }
            
            // Perform redirect
            RedirectView redirectView = new RedirectView();
            redirectView.setUrl(originalUrl);
            redirectView.setStatusCode(HttpStatus.MOVED_PERMANENTLY);
            return redirectView;
            
        } catch (Exception e) {
            log.error("Redirect failed for short code: {}", shortCode, e);
            // Redirect to frontend 404 page
            RedirectView redirectView = new RedirectView();
            redirectView.setUrl(getFrontendUrl() + "/error/404");
            redirectView.setStatusCode(HttpStatus.TEMPORARY_REDIRECT);
            return redirectView;
        }
    }
    
    private String getFrontendUrl() {
        // Get frontend URL from environment or use default
        String frontendUrl = System.getenv("FRONTEND_URL");
        return frontendUrl != null ? frontendUrl : "http://localhost:4200";
    }
}
