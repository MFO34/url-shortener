package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.dto.UrlDetailsResponse;

public interface UrlService {
    
    /**
     * Shorten a URL
     */
    CreateUrlResponse shortenUrl(CreateUrlRequest request);
    
    /**
     * Get original URL by short code (for redirect)
     */
    String getOriginalUrl(String shortCode);
    
    /**
     * Get URL details by short code
     */
    UrlDetailsResponse getUrlDetails(String shortCode);
    
    /**
     * Delete expired URLs (cleanup task)
     */
    void deleteExpiredUrls();
}
