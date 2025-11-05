package com.urlshortener.repository;

import com.urlshortener.entity.ShortenedUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<ShortenedUrl, Long> {
    
    /**
     * Find URL by short code
     */
    Optional<ShortenedUrl> findByShortCode(String shortCode);
    
    /**
     * Check if short code exists
     */
    boolean existsByShortCode(String shortCode);
    
    /**
     * Find popular URLs (click count > minClicks)
     */
    @Query("SELECT u FROM ShortenedUrl u WHERE u.clickCount > :minClicks ORDER BY u.clickCount DESC")
    List<ShortenedUrl> findPopularUrls(@Param("minClicks") int minClicks);
    
    /**
     * Delete expired URLs
     */
    void deleteByExpiresAtBefore(LocalDateTime dateTime);
    
    /**
     * Count total URLs
     */
    long count();
}
