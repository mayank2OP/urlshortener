package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.dto.MyUrlResponse;
import com.mayank.urlshortener.dto.ShortenUrlRequest;
import com.mayank.urlshortener.dto.UrlAnalyticsResponse;
import com.mayank.urlshortener.dto.UrlResponse;
import com.mayank.urlshortener.service.UrlService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/url")
@Tag(name = "URL Management")
public class UrlController {

    private final UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @Operation(summary = "Get My URLs")
    @GetMapping("/my-urls")
    public List<MyUrlResponse> getMyUrls() {

        return urlService.getMyUrls();
    }

    @Operation(summary = "Redirect to Original URL")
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

    @Operation(summary = "Get URL Analytics")
    @GetMapping("/analytics/{id}")
    public UrlAnalyticsResponse analytics(
            @PathVariable Long id) {

        return urlService.getAnalytics(id);
    }

    @Operation(summary = "Create Short URL")
    @PostMapping("/shorten")
    public UrlResponse shorten(
            @Valid
            @RequestBody
            ShortenUrlRequest request) {

        return urlService.shortenUrl(request);
    }
}