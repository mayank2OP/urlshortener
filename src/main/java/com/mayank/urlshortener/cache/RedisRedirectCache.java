package com.mayank.urlshortener.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mayank.urlshortener.config.AppCacheProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
@ConditionalOnProperty(
        name = "app.redis.enabled",
        havingValue = "true",
        matchIfMissing = false)
public class RedisRedirectCache implements RedirectCache {

    private static final Logger log =
            LoggerFactory.getLogger(RedisRedirectCache.class);

    private static final String KEY_PREFIX = "redirect:v1:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final AppCacheProperties cacheProperties;

    public RedisRedirectCache(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            AppCacheProperties cacheProperties) {

        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.cacheProperties = cacheProperties;
    }

    @Override
    public Optional<CachedRedirectEntry> get(String shortCode) {
        try {
            String json =
                    redisTemplate.opsForValue().get(key(shortCode));

            if (json == null) {
                return Optional.empty();
            }

            return Optional.of(
                    objectMapper.readValue(
                            json,
                            CachedRedirectEntry.class));
        } catch (Exception ex) {
            log.warn(
                    "Redis redirect cache read failed for {}: {}",
                    shortCode,
                    ex.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public void putPositive(
            String shortCode,
            CachedRedirectEntry entry) {

        try {
            String json = objectMapper.writeValueAsString(entry);
            redisTemplate.opsForValue().set(
                    key(shortCode),
                    json,
                    cacheProperties.getRedirectTtl());
        } catch (JsonProcessingException ex) {
            log.warn(
                    "Redis redirect cache write failed for {}: {}",
                    shortCode,
                    ex.getMessage());
        } catch (Exception ex) {
            log.warn(
                    "Redis redirect cache write failed for {}: {}",
                    shortCode,
                    ex.getMessage());
        }
    }

    @Override
    public void putNegative(String shortCode) {
        try {
            String json = objectMapper.writeValueAsString(
                    CachedRedirectEntry.negativeMarker());
            redisTemplate.opsForValue().set(
                    key(shortCode),
                    json,
                    cacheProperties.getNegativeTtl());
        } catch (Exception ex) {
            log.warn(
                    "Redis negative cache write failed for {}: {}",
                    shortCode,
                    ex.getMessage());
        }
    }

    @Override
    public void evict(String shortCode) {
        try {
            redisTemplate.delete(key(shortCode));
        } catch (Exception ex) {
            log.warn(
                    "Redis cache evict failed for {}: {}",
                    shortCode,
                    ex.getMessage());
        }
    }

    private static String key(String shortCode) {
        return KEY_PREFIX + shortCode;
    }
}
