
package com.urlshortener.service;

import com.urlshortener.entity.Url;
import com.urlshortener.entity.IdempotencyRecord;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.IdempotencyRepository;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.exception.UrlExpiredException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class UrlService {

    private final UrlRepository urlRepository;
    private final RedisCacheService redisCacheService;
    private final IdempotencyRepository idempotencyRepository;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public UrlService(
            UrlRepository urlRepository,
            RedisCacheService redisCacheService,
            IdempotencyRepository idempotencyRepository) {

        this.urlRepository = urlRepository;
        this.redisCacheService = redisCacheService;
        this.idempotencyRepository = idempotencyRepository;
    }

    public Url shortenUrl(String originalUrl, LocalDateTime expiresAt) {

        String shortCode;

        do {
            shortCode = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 7);

        } while (urlRepository.existsByShortCode(shortCode));

        return saveUrl(originalUrl, shortCode, expiresAt);
    }

    @Transactional
    public synchronized Url shortenUrlWithIdempotency(
            String originalUrl,
            LocalDateTime expiresAt,
            String idempotencyKey) {

        IdempotencyRecord record = idempotencyRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (record != null) {
            Url existingUrl = urlRepository
                    .findByShortCode(record.getShortCode())
                    .orElse(null);

            if (existingUrl != null) {
                return existingUrl;
            }
        }

        Url savedUrl = shortenUrl(originalUrl, expiresAt);

        if (record == null) {
            record = new IdempotencyRecord();
            record.setIdempotencyKey(idempotencyKey);
        }

        record.setShortCode(savedUrl.getShortCode());
        record.setCreatedAt(LocalDateTime.now());

        idempotencyRepository.save(record);

        return savedUrl;
    }

    public Url createCustomUrl(
            String originalUrl,
            String customCode,
            LocalDateTime expiresAt) {

        if (urlRepository.existsByShortCode(customCode)) {
            throw new RuntimeException(
                    "Custom short code already exists");
        }

        return saveUrl(originalUrl, customCode, expiresAt);
    }

    private Url saveUrl(
            String originalUrl,
            String shortCode,
            LocalDateTime expiresAt) {

        Url url = new Url();

        url.setOriginalUrl(originalUrl);
        url.setShortCode(shortCode);
        url.setCreatedAt(LocalDateTime.now());
        url.setClickCount(0L);
        url.setExpiresAt(expiresAt);

        return urlRepository.save(url);
    }

    @Transactional
    public Url getOriginalUrl(String shortCode) {

        String cachedData = redisCacheService.get(shortCode);

        Url url;

        if (cachedData != null) {

            String[] parts = cachedData.split("\n", -1);

            if (parts.length != 2) {
                redisCacheService.delete(shortCode);
                url = getOriginalUrlFromDatabase(shortCode);
                cachedData = null;
            } else {
                url = new Url();
                url.setShortCode(shortCode);
                url.setOriginalUrl(parts[0]);

                if (!parts[1].isEmpty()) {
                    url.setExpiresAt(
                            LocalDateTime.parse(parts[1], FORMATTER));
                }
            }

        } else {
            url = getOriginalUrlFromDatabase(shortCode);
        }

        if (url.getExpiresAt() != null &&
                !url.getExpiresAt().isAfter(LocalDateTime.now())) {

            redisCacheService.delete(shortCode);

            throw new UrlExpiredException(
                    "Short URL has expired");
        }

        if (cachedData == null) {
            redisCacheService.put(
                    shortCode,
                    url.getOriginalUrl(),
                    url.getExpiresAt());
        }

        urlRepository.incrementClickCount(shortCode);

        return url;
    }

    private Url getOriginalUrlFromDatabase(String shortCode) {

        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "Short URL not found"));
    }

    public Url getUrlByShortCode(String shortCode) {

        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "Short URL not found"));
    }

    @Transactional
    public void deleteUrl(String shortCode) {

        Url url = getUrlByShortCode(shortCode);

        redisCacheService.delete(shortCode);

        urlRepository.delete(url);
    }

    @Transactional
    public Url updateOriginalUrl(
            String shortCode,
            String newOriginalUrl) {

        Url url = getUrlByShortCode(shortCode);

        url.setOriginalUrl(newOriginalUrl);

        Url updatedUrl = urlRepository.save(url);

        redisCacheService.delete(shortCode);

        return updatedUrl;
    }
}
