package com.urlshortener.controller;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.dto.UrlDetailsResponse;
import com.urlshortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UrlController {
    
    private final UrlService urlService;
    
    /**
     * Create shortened URL
     * POST /api/urls
     */
    @PostMapping("/api/urls")
    public ResponseEntity<CreateUrlResponse> createShortUrl(
            @Valid @RequestBody CreateUrlRequest request) {
        
        log.info("Creating short URL for: {}", request.getOriginalUrl());
        CreateUrlResponse response = urlService.shortenUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Get URL details
     * GET /api/urls/{shortCode}
     */
    @GetMapping("/api/urls/{shortCode}")
    public ResponseEntity<UrlDetailsResponse> getUrlDetails(
            @PathVariable String shortCode) {
        
        log.info("Getting URL details for: {}", shortCode);
        UrlDetailsResponse response = urlService.getUrlDetails(shortCode);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Redirect to original URL
     * GET /{shortCode}
     */
    @GetMapping("/{shortCode}")
    public RedirectView redirect(@PathVariable String shortCode) {
        log.info("Redirecting short code: {}", shortCode);
        String originalUrl = urlService.getOriginalUrl(shortCode);
        return new RedirectView(originalUrl);
    }
}
