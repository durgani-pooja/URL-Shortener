
package com.urlshortener.controller;

import com.urlshortener.entity.Url;
import com.urlshortener.service.UrlService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/urls")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/shorten")
    public ResponseEntity<Map<String, String>> shortenUrl(
            @RequestHeader(value = "Idempotency-Key", required = false)
            String idempotencyKey,
            @RequestBody Map<String, String> request) {

        String originalUrl = request.get("originalUrl");
        String expiry = request.get("expiresAt");

        if (!isValidUrl(originalUrl)) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Please provide a valid HTTP or HTTPS URL"));
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()
                || idempotencyKey.length() > 100) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "A valid Idempotency-Key header is required"));
        }

        LocalDateTime expiresAt;

        try {
            expiresAt = parseExpiry(expiry);
        } catch (RuntimeException exception) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid expiry date"));
        }

        Url savedUrl = urlService.shortenUrlWithIdempotency(
                originalUrl, expiresAt, idempotencyKey);

        return ResponseEntity.ok(
                Map.of(
                        "originalUrl", savedUrl.getOriginalUrl(),
                        "shortCode", savedUrl.getShortCode(),
                        "shortUrl", "http://localhost:8080/" + savedUrl.getShortCode()
                )
        );
    }

    @PostMapping("/custom")
    public ResponseEntity<Map<String, String>> createCustomUrl(
            @RequestBody Map<String, String> request) {

        String originalUrl = request.get("originalUrl");
        String customCode = request.get("customCode");
        String expiry = request.get("expiresAt");

        if (!isValidUrl(originalUrl)) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Please provide a valid HTTP or HTTPS URL"));
        }

        if (customCode == null ||
                !customCode.matches("[a-zA-Z0-9_-]{4,20}")) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Custom code must be 4-20 characters"));
        }

        try {
            LocalDateTime expiresAt = parseExpiry(expiry);

            Url savedUrl = urlService.createCustomUrl(
                    originalUrl, customCode, expiresAt);

            return ResponseEntity.ok(
                    Map.of(
                            "originalUrl", savedUrl.getOriginalUrl(),
                            "shortCode", savedUrl.getShortCode(),
                            "shortUrl", "http://localhost:8080/" + savedUrl.getShortCode()
                    )
            );
        } catch (RuntimeException exception) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", exception.getMessage() == null
                            ? "Invalid request" : exception.getMessage()));
        }
    }

    @PutMapping("/{shortCode}")
    public ResponseEntity<Map<String, String>> updateUrl(
            @PathVariable String shortCode,
            @RequestBody Map<String, String> request) {

        String newOriginalUrl = request.get("originalUrl");

        if (!isValidUrl(newOriginalUrl)) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Please provide a valid HTTP or HTTPS URL"));
        }

        Url updatedUrl = urlService.updateOriginalUrl(
                shortCode, newOriginalUrl);

        return ResponseEntity.ok(
                Map.of(
                        "message", "URL updated successfully",
                        "shortCode", updatedUrl.getShortCode(),
                        "originalUrl", updatedUrl.getOriginalUrl()
                )
        );
    }

    @DeleteMapping("/{shortCode}")
    public ResponseEntity<Map<String, String>> deleteUrl(
            @PathVariable String shortCode) {

        urlService.deleteUrl(shortCode);

        return ResponseEntity.ok(
                Map.of("message", "Short URL deleted successfully"));
    }

    private boolean isValidUrl(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }

        try {
            URI uri = URI.create(url);

            return ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null
                    && uri.getHost().contains(".");
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private LocalDateTime parseExpiry(String expiry) {
        if (expiry == null || expiry.isBlank()) {
            return null;
        }

        LocalDateTime expiresAt = LocalDateTime.parse(expiry);

        if (!expiresAt.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Expiry date must be in the future");
        }

        return expiresAt;
    }
}
