package com.urlshortener.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UrlRequest {
    @NotBlank(message = "URL is required")
    @Size(max = 2048, message = "URL too long")
    @Pattern(regexp = "^https?://.*", message = "URL must start with http:// or https://")
    private String originalUrl;
    
    @Size(max = 50, message = "Custom alias too long")
    @Pattern(regexp = "^[a-zA-Z0-9_-]*$", 
             message = "Custom alias can only contain alphanumeric characters, hyphens and underscores")
    private String customAlias;
}
