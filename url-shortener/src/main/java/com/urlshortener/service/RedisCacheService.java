
package com.urlshortener.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class RedisCacheService {

    private final StringRedisTemplate redisTemplate;

    private static final Duration CACHE_TTL =
            Duration.ofMinutes(10);

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public RedisCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String get(String shortCode) {
        return redisTemplate.opsForValue()
                .get(buildKey(shortCode));
    }

    public void put(
            String shortCode,
            String originalUrl,
            LocalDateTime expiresAt) {

        String value = originalUrl + "\n" +
                (expiresAt == null
                        ? ""
                        : expiresAt.format(FORMATTER));

        Duration ttl = CACHE_TTL;

        if (expiresAt != null) {
            Duration remaining =
                    Duration.between(
                            LocalDateTime.now(),
                            expiresAt);

            if (remaining.isZero() || remaining.isNegative()) {
                delete(shortCode);
                return;
            }

            if (remaining.compareTo(ttl) < 0) {
                ttl = remaining;
            }
        }

        redisTemplate.opsForValue().set(
                buildKey(shortCode),
                value,
                ttl);
    }

    public void delete(String shortCode) {
        redisTemplate.delete(buildKey(shortCode));
    }

    private String buildKey(String shortCode) {
        return "url:" + shortCode;
    }
}
