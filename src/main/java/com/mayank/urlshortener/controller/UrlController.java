package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.dto.ShortenUrlRequest;
import com.mayank.urlshortener.dto.UrlAnalyticsResponse;
import com.mayank.urlshortener.dto.UrlResponse;
import com.mayank.urlshortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/url")
public class UrlController {

    private final UrlService urlService;

    public UrlController(
            UrlService urlService) {

        this.urlService = urlService;
    }
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode) {

        String longUrl =
                urlService.getOriginalUrl(shortCode);

        return ResponseEntity
                .status(302)
                .header(
                        HttpHeaders.LOCATION,
                        longUrl
                )
                .build();
    }
    
    @GetMapping("/analytics/{id}")
    public UrlAnalyticsResponse analytics(
            @PathVariable Long id) {

        return urlService.getAnalytics(id);
    }

    @PostMapping("/shorten")
    public UrlResponse shorten(
            @Valid
            @RequestBody
            ShortenUrlRequest request) {

        return urlService.shortenUrl(
                request
        );
    }
}