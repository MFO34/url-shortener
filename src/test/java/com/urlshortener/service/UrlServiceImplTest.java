package com.urlshortener.service;

import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.dto.CreateUrlResponse;
import com.urlshortener.entity.ShortenedUrl;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UrlService Unit Tests")
class UrlServiceImplTest {
    
    @Mock
    private UrlRepository urlRepository;
    
    @InjectMocks
    private UrlServiceImpl urlService;
    
    @BeforeEach
    void setUp() {
        // Set baseUrl using reflection (private field)
        ReflectionTestUtils.setField(urlService, "baseUrl", "http://localhost:8080");
    }
    
    @Test
    @DisplayName("Should shorten URL successfully")
    void shouldShortenUrlSuccessfully() {
        // Given (Hazırlık)
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        request.setExpiresInDays(30);
        
        ShortenedUrl savedUrl = new ShortenedUrl();
        savedUrl.setId(1L);
        savedUrl.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        savedUrl.setShortCode("abc123");
        savedUrl.setCreatedAt(LocalDateTime.now());
        savedUrl.setExpiresAt(LocalDateTime.now().plusDays(30));
        savedUrl.setClickCount(0);
        
        // Mock behavior
        when(urlRepository.existsByShortCode(anyString())).thenReturn(false);
        when(urlRepository.save(any(ShortenedUrl.class))).thenReturn(savedUrl);
        
        // When (Test edilecek method)
        CreateUrlResponse response = urlService.shortenUrl(request);
        
        // Then (Assertion)
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getOriginalUrl()).isEqualTo("https://github.com/MFO34/task-queue-system");
        assertThat(response.getShortCode()).isEqualTo("abc123");
        assertThat(response.getShortUrl()).isEqualTo("http://localhost:8080/abc123");
        
        // Verify interactions
        verify(urlRepository, times(1)).existsByShortCode(anyString());
        verify(urlRepository, times(1)).save(any(ShortenedUrl.class));
    }
    
    @Test
    @DisplayName("Should get original URL successfully")
    void shouldGetOriginalUrlSuccessfully() {
        // Given
        String shortCode = "abc123";
        ShortenedUrl url = new ShortenedUrl();
        url.setId(1L);
        url.setShortCode(shortCode);
        url.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        url.setExpiresAt(LocalDateTime.now().plusDays(30));
        url.setClickCount(0);
        
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.of(url));
        when(urlRepository.save(any(ShortenedUrl.class))).thenReturn(url);
        
        // When
        String originalUrl = urlService.getOriginalUrl(shortCode);
        
        // Then
        assertThat(originalUrl).isEqualTo("https://github.com/MFO34/task-queue-system");
        assertThat(url.getClickCount()).isEqualTo(1);  // Click count increased
        assertThat(url.getLastAccessedAt()).isNotNull();
        
        verify(urlRepository, times(1)).findByShortCode(shortCode);
        verify(urlRepository, times(1)).save(url);
    }
    
    @Test
    @DisplayName("Should throw UrlNotFoundException when short code not exists")
    void shouldThrowUrlNotFoundExceptionWhenShortCodeNotExists() {
        // Given
        String shortCode = "notexist";
        when(urlRepository.findByShortCode(shortCode)).thenReturn(Optional.empty());
        
        // When & Then
        assertThatThrownBy(() -> urlService.getOriginalUrl(shortCode))
            .isInstanceOf(UrlNotFoundException.class)
            .hasMessageContaining("URL not found: notexist");
        
        verify(urlRepository, times(1)).findByShortCode(shortCode);
        verify(urlRepository, never()).save(any());
    }
}
