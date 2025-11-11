package com.urlshortener.service;

import com.urlshortener.model.Click;
import com.urlshortener.model.Url;
import com.urlshortener.repository.ClickRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClickService {
    
    private final ClickRepository clickRepository;
    
    @Transactional
    public void recordClick(Url url, HttpServletRequest request) {
        try {
            Click click = Click.builder()
                    .url(url)
                    .ipAddress(getClientIp(request))
                    .userAgent(getUserAgent(request))
                    .referer(getReferer(request))
                    .country(extractCountryFromIp(getClientIp(request)))
                    .build();
            
            clickRepository.save(click);
            log.debug("Click recorded for URL: {}", url.getShortCode());
        } catch (Exception e) {
            // Don't fail the redirect if click recording fails
            log.error("Failed to record click for URL: {}", url.getShortCode(), e);
        }
    }
    
    @Transactional(readOnly = true)
    public List<Click> getUrlClicks(Long urlId) {
        return clickRepository.findByUrlIdOrderByCreatedAtDesc(urlId);
    }
    
    @Transactional(readOnly = true)
    public List<Click> getRecentClicks(Long urlId, int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return clickRepository.findRecentClicksByUrlId(urlId, since);
    }
    
    @Transactional(readOnly = true)
    public long getClickCount(Long urlId) {
        return clickRepository.countByUrlId(urlId);
    }
    
    private String getClientIp(HttpServletRequest request) {
        // Check for proxy headers first
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // If multiple IPs in X-Forwarded-For, take the first one
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        // Anonymize IP for privacy (remove last octet)
        if (ip != null && ip.contains(".")) {
            String[] parts = ip.split("\\.");
            if (parts.length == 4) {
                ip = parts[0] + "." + parts[1] + "." + parts[2] + ".0";
            }
        }
        
        return ip != null ? ip.substring(0, Math.min(ip.length(), 45)) : "unknown";
    }
    
    private String getUserAgent(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) {
            return "unknown";
        }
        // Truncate to prevent database issues
        return userAgent.substring(0, Math.min(userAgent.length(), 500));
    }
    
    private String getReferer(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null) {
            return "direct";
        }
        // Truncate to prevent database issues
        return referer.substring(0, Math.min(referer.length(), 500));
    }
    
    private String extractCountryFromIp(String ip) {
        // In production, you would use a GeoIP service like MaxMind
        // For now, return unknown
        // TODO: Integrate with GeoIP service
        return "unknown";
    }
}
