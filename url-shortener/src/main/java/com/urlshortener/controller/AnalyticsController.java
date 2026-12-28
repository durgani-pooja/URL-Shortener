
package com.urlshortener.controller;

import com.urlshortener.entity.Url;
import com.urlshortener.repository.UrlRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final UrlRepository urlRepository;

    public AnalyticsController(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @GetMapping
    public Page<Url> getAllUrls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater and size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("createdAt").descending());

        return urlRepository.findAll(pageable);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Url> getUrlStatistics(
            @PathVariable String shortCode) {

        return urlRepository.findByShortCode(shortCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
