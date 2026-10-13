package com.mayank.urlshortener.dto;

import com.mayank.urlshortener.cache.CacheStatus;

public record RedirectResolution(
        String longUrl,
        CacheStatus cacheStatus) {
}
