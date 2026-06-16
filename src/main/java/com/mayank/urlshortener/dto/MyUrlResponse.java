package com.mayank.urlshortener.dto;

public record MyUrlResponse(
        Long id,
        String longUrl,
        String shortCode,
        Long clickCount
) {}