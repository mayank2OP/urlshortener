package com.mayank.urlshortener.ratelimit;

import com.mayank.urlshortener.config.AppRateLimitProperties;
import com.mayank.urlshortener.config.AppRedisProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Fixed-window counter in Redis (INCR + TTL). Chosen over Bucket4j here to keep
 * dependencies minimal while still sharing state across instances behind Render.
 */
@Component
public class RedisRateLimiter {

    private static final Logger log =
            LoggerFactory.getLogger(RedisRateLimiter.class);

    private final ObjectProvider<StringRedisTemplate> redisTemplate;
    private final AppRateLimitProperties properties;
    private final AppRedisProperties redisProperties;

    public RedisRateLimiter(
            ObjectProvider<StringRedisTemplate> redisTemplate,
            AppRateLimitProperties properties,
            AppRedisProperties redisProperties) {

        this.redisTemplate = redisTemplate;
        this.properties = properties;
        this.redisProperties = redisProperties;
    }

    public RateLimitDecision check(
            String bucketKey,
            int limitPerMinute) {

        StringRedisTemplate template =
                redisTemplate.getIfAvailable();

        if (!redisProperties.isEnabled()
                || template == null) {
            return RateLimitDecision.allowed(
                    limitPerMinute,
                    limitPerMinute);
        }

        try {
            long window = Instant.now().getEpochSecond() / 60;
            String key = "rl:" + bucketKey + ":" + window;

            Long count = template.opsForValue().increment(key);
            if (count != null && count == 1L) {
                template.expire(
                        key,
                        Duration.ofMinutes(2));
            }

            long used = count == null ? 0L : count;
            long remaining = Math.max(0, limitPerMinute - used);

            if (used > limitPerMinute) {
                return RateLimitDecision.denied(
                        limitPerMinute,
                        secondsUntilNextMinute());
            }

            return RateLimitDecision.allowed(
                    limitPerMinute,
                    remaining);
        } catch (Exception ex) {
            log.warn("Rate limit Redis error: {}", ex.getMessage());
            if (properties.isFailOpen()) {
                return RateLimitDecision.allowed(
                        limitPerMinute,
                        limitPerMinute);
            }
            return RateLimitDecision.denied(
                    limitPerMinute,
                    60);
        }
    }

    private static long secondsUntilNextMinute() {
        long now = Instant.now().getEpochSecond();
        return 60 - (now % 60);
    }
}
