
package com.urlshortener.service;

import com.urlshortener.entity.Url;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.exception.UrlNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private RedisCacheService redisCacheService;

    @InjectMocks
    private UrlService urlService;

    @Test
    void testShortenUrl() {
        when(urlRepository.existsByShortCode(anyString()))
                .thenReturn(false);

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url result = urlService.shortenUrl(
                "https://www.google.com", null);

        assertNotNull(result);
        assertEquals("https://www.google.com", result.getOriginalUrl());
        assertEquals(7, result.getShortCode().length());
        assertEquals(0L, result.getClickCount());
    }

    @Test
    void testGetUrlByShortCode() {
        Url url = new Url();
        url.setShortCode("test123");
        url.setOriginalUrl("https://www.google.com");

        when(urlRepository.findByShortCode("test123"))
                .thenReturn(Optional.of(url));

        Url result = urlService.getUrlByShortCode("test123");

        assertEquals("test123", result.getShortCode());
        assertEquals("https://www.google.com", result.getOriginalUrl());
    }

    @Test
    void testDeleteUrl() {
        Url url = new Url();
        url.setShortCode("test123");

        when(urlRepository.findByShortCode("test123"))
                .thenReturn(Optional.of(url));

        urlService.deleteUrl("test123");

        verify(redisCacheService).delete("test123");
        verify(urlRepository).delete(url);
    }

    @Test
    void testUpdateOriginalUrl() {
        Url url = new Url();
        url.setShortCode("test123");
        url.setOriginalUrl("https://www.google.com");

        when(urlRepository.findByShortCode("test123"))
                .thenReturn(Optional.of(url));

        when(urlRepository.save(any(Url.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Url result = urlService.updateOriginalUrl(
                "test123", "https://www.amazon.com");

        assertEquals("https://www.amazon.com", result.getOriginalUrl());
        verify(redisCacheService).delete("test123");
    }

    @Test
    void testUrlNotFound() {
        when(urlRepository.findByShortCode("missing"))
                .thenReturn(Optional.empty());

        assertThrows(
                UrlNotFoundException.class,
                () -> urlService.getUrlByShortCode("missing")
        );
    }
}
