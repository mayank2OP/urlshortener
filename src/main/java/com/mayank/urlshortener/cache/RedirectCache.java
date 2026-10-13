package com.mayank.urlshortener.cache;

import java.util.Optional;

public interface RedirectCache {

    Optional<CachedRedirectEntry> get(String shortCode);

    void putPositive(
            String shortCode,
            CachedRedirectEntry entry);

    void putNegative(String shortCode);

    void evict(String shortCode);
}
