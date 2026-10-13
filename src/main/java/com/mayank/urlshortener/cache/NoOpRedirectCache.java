package com.mayank.urlshortener.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@ConditionalOnProperty(
        name = "app.redis.enabled",
        havingValue = "false")
public class NoOpRedirectCache implements RedirectCache {

    @Override
    public Optional<CachedRedirectEntry> get(String shortCode) {
        return Optional.empty();
    }

    @Override
    public void putPositive(
            String shortCode,
            CachedRedirectEntry entry) {
    }

    @Override
    public void putNegative(String shortCode) {
    }

    @Override
    public void evict(String shortCode) {
    }
}
