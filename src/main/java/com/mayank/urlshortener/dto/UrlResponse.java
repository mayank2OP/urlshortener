package com.mayank.urlshortener.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UrlResponse {

    private Long id;
    private String longUrl;
    private String shortCode;
    private String shortUrl;
}