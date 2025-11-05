package com.urlshortener.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.urlshortener.dto.CreateUrlRequest;
import com.urlshortener.entity.ShortenedUrl;
import com.urlshortener.repository.UrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DisplayName("UrlController Integration Tests")
class UrlControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private UrlRepository urlRepository;
    
    @BeforeEach
    void setUp() {
        urlRepository.deleteAll();
    }
    
    @Test
    @DisplayName("Should create shortened URL successfully")
    void shouldCreateShortenedUrlSuccessfully() throws Exception {
        // Given
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        request.setExpiresInDays(30);
        
        // When & Then
        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.originalUrl").value("https://github.com/MFO34/task-queue-system"))
            .andExpect(jsonPath("$.shortCode").isNotEmpty())
            .andExpect(jsonPath("$.shortUrl").value(containsString("http://localhost:8080/")))
            .andExpect(jsonPath("$.createdAt").exists())
            .andExpect(jsonPath("$.expiresAt").exists());
    }
    
    @Test
    @DisplayName("Should get URL details successfully")
    void shouldGetUrlDetailsSuccessfully() throws Exception {
        // Given
        ShortenedUrl url = new ShortenedUrl();
        url.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        url.setShortCode("test123");
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiresAt(LocalDateTime.now().plusDays(30));
        url.setClickCount(5);
        url.setLastAccessedAt(LocalDateTime.now());
        
        urlRepository.save(url);
        
        // When & Then
        mockMvc.perform(get("/api/urls/test123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shortCode").value("test123"))
            .andExpect(jsonPath("$.originalUrl").value("https://github.com/MFO34/task-queue-system"))
            .andExpect(jsonPath("$.clickCount").value(5));
    }
    
    @Test
    @DisplayName("Should return 404 when URL not found")
    void shouldReturn404WhenUrlNotFound() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/urls/notexist"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").value(containsString("URL not found")));
    }
    
    @Test
    @DisplayName("Should redirect to original URL")
    void shouldRedirectToOriginalUrl() throws Exception {
        // Given
        ShortenedUrl url = new ShortenedUrl();
        url.setOriginalUrl("https://github.com/MFO34/task-queue-system");
        url.setShortCode("redir123");
        url.setCreatedAt(LocalDateTime.now());
        url.setExpiresAt(LocalDateTime.now().plusDays(30));
        url.setClickCount(0);
        
        urlRepository.save(url);
        
        // When & Then
        mockMvc.perform(get("/redir123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("https://github.com/MFO34/task-queue-system"));
    }
    
    @Test
    @DisplayName("Should return 400 for invalid URL format")
    void shouldReturn400ForInvalidUrlFormat() throws Exception {
        // Given
        CreateUrlRequest request = new CreateUrlRequest();
        request.setOriginalUrl("invalid-url");  // No http://
        
        // When & Then
        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"));
    }
}
