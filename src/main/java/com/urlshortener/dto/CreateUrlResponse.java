package com.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUrlResponse {
    
    private Long id;
    private String originalUrl;
    private String shortCode;
    private String shortUrl;  // Full URL: http://localhost:8080/abc123
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
