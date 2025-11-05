package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.dto.UrlDetailsResponse;
import com.urlshortener.entity.ShortenedUrl;
import com.urlshortener.exception.DuplicateShortCodeException;
import com.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class UrlServiceImpl implements UrlService {
    
    private final UrlRepository urlRepository;
    
    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;
    
    private static final String BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int SHORT_CODE_LENGTH = 7;
    private static final Random RANDOM = new Random();
    
    @Override
    @Transactional
    public CreateUrlResponse shortenUrl(CreateUrlRequest request) {
        log.info("Shortening URL: {}", request.getOriginalUrl());
        
        // 1. Generate or use custom short code
        String shortCode = request.getCustomCode() != null && !request.getCustomCode().isBlank()
            ? request.getCustomCode()
            : generateShortCode();
        
        // 2. Check if short code already exists
        if (urlRepository.existsByShortCode(shortCode)) {
            log.warn("Short code already exists: {}", shortCode);
            throw new DuplicateShortCodeException("Short code already exists: " + shortCode);
        }
        
        // 3. Create entity
        ShortenedUrl url = new ShortenedUrl();
        url.setOriginalUrl(request.getOriginalUrl());
        url.setShortCode(shortCode);
        url.setClickCount(0);
        
        // Set expiration
        if (request.getExpiresInDays() != null) {
            url.setExpiresAt(LocalDateTime.now().plusDays(request.getExpiresInDays()));
        }
        // else: @PrePersist will set default 30 days
        
        // 4. Save to database
        ShortenedUrl saved = urlRepository.save(url);
        log.info("URL shortened successfully: {}", shortCode);
        
        // 5. Build response
        return CreateUrlResponse.builder()
            .id(saved.getId())
            .originalUrl(saved.getOriginalUrl())
            .shortCode(saved.getShortCode())
            .shortUrl(baseUrl + "/" + saved.getShortCode())
            .createdAt(saved.getCreatedAt())
            .expiresAt(saved.getExpiresAt())
            .build();
    }
    
    @Override
    @Transactional
    public String getOriginalUrl(String shortCode) {
        log.info("Getting original URL for: {}", shortCode);
        
        ShortenedUrl url = urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException("URL not found: " + shortCode));
        
        // Check if expired
        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            log.warn("URL expired: {}", shortCode);
            throw new UrlExpiredException("URL has expired: " + shortCode);
        }
        
        // Update analytics
        url.setClickCount(url.getClickCount() + 1);
        url.setLastAccessedAt(LocalDateTime.now());
        urlRepository.save(url);
        
        log.info("Redirecting to: {}", url.getOriginalUrl());
        return url.getOriginalUrl();
    }
    
    @Override
    public UrlDetailsResponse getUrlDetails(String shortCode) {
        log.info("Getting URL details for: {}", shortCode);
        
        ShortenedUrl url = urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException("URL not found: " + shortCode));
        
        return UrlDetailsResponse.builder()
            .id(url.getId())
            .originalUrl(url.getOriginalUrl())
            .shortCode(url.getShortCode())
            .shortUrl(baseUrl + "/" + url.getShortCode())
            .createdAt(url.getCreatedAt())
            .expiresAt(url.getExpiresAt())
            .clickCount(url.getClickCount())
            .lastAccessedAt(url.getLastAccessedAt())
            .build();
    }
    
    @Override
    @Transactional
    public void deleteExpiredUrls() {
        log.info("Deleting expired URLs");
        urlRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }
    
    /**
     * Generate random Base62 short code
     */
    private String generateShortCode() {
        StringBuilder sb = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            int randomIndex = RANDOM.nextInt(BASE62_CHARS.length());
            sb.append(BASE62_CHARS.charAt(randomIndex));
        }
        return sb.toString();
    }
}
