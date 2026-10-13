package com.mayank.urlshortener.controller;

import com.mayank.urlshortener.service.UrlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class RedirectController {

    private final UrlService urlService;

    public RedirectController(
            UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode) {

        var resolution =
                urlService.resolveRedirect(shortCode);

        return ResponseEntity
                .status(302)
                .header(
                        HttpHeaders.LOCATION,
                        resolution.longUrl())
                .header(
                        "X-Cache-Status",
                        resolution.cacheStatus().name())
                .build();
    }
}