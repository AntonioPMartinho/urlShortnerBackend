package com.urlshortener.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "urls", indexes = {
    @Index(name = "idx_url_short_code", columnList = "shortCode", unique = true),
    @Index(name = "idx_url_user", columnList = "user_id")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Url {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Original URL is required")
    @Size(max = 2048, message = "URL too long")
    @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
    @Column(nullable = false, length = 2048)
    private String originalUrl;
    
    @NotBlank(message = "Short code is required")
    @Size(min = 6, max = 10, message = "Short code must be between 6 and 10 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Short code can only contain alphanumeric characters, hyphens and underscores")
    @Column(nullable = false, unique = true, length = 10)
    private String shortCode;
    
    @Size(max = 50, message = "Custom alias too long")
    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", message = "Custom alias can only contain alphanumeric characters, hyphens and underscores")
    @Column(length = 50)
    private String customAlias;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @OneToMany(mappedBy = "url", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Click> clicks;
    
    @Column(nullable = false)
    @Builder.Default
    private Long clickCount = 0L;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
    
    @Column
    private LocalDateTime expiresAt;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public void incrementClickCount() {
        this.clickCount++;
    }
    
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }
}
