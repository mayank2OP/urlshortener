package com.mayank.urlshortener.dto;

import java.time.LocalDateTime;

public record MyUrlResponse(
        Long id,
        String longUrl,
        String shortUrl,
        Long clickCount,
        LocalDateTime createdAt,
        LocalDateTime lastAccessed
) {}