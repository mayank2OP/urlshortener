package com.mayank.urlshortener.service;

import com.mayank.urlshortener.cache.CacheStatus;
import com.mayank.urlshortener.cache.CachedRedirectEntry;
import com.mayank.urlshortener.cache.RedirectCache;
import com.mayank.urlshortener.dto.MyUrlResponse;
import com.mayank.urlshortener.dto.RedirectResolution;
import com.mayank.urlshortener.dto.ShortenUrlRequest;
import com.mayank.urlshortener.dto.UrlAnalyticsResponse;
import com.mayank.urlshortener.dto.UrlResponse;
import com.mayank.urlshortener.entity.Url;
import com.mayank.urlshortener.entity.User;
import com.mayank.urlshortener.exception.UrlNotFoundException;
import com.mayank.urlshortener.repository.UrlRepository;
import com.mayank.urlshortener.util.Base62Generator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@Service
public class UrlService {

    @Value("${app.base-url}")
    private String baseUrl;

    private final UserService userService;
    private final UrlRepository urlRepository;
    private final RedirectCache redirectCache;
    private final ClickAnalyticsService clickAnalyticsService;

    public UrlService(
            UrlRepository urlRepository,
            UserService userService,
            RedirectCache redirectCache,
            ClickAnalyticsService clickAnalyticsService) {

        this.urlRepository = urlRepository;
        this.userService = userService;
        this.redirectCache = redirectCache;
        this.clickAnalyticsService = clickAnalyticsService;
    }

    public List<MyUrlResponse> getMyUrls() {

        User currentUser =
                userService.getCurrentUser();

        return urlRepository
                .findByUser(currentUser)
                .stream()
                .map(url ->
                        new MyUrlResponse(
                                url.getId(),
                                url.getLongUrl(),
                                baseUrl + "/" + url.getShortCode(),
                                url.getClickCount(),
                                url.getCreatedAt(),
                                url.getLastAccessed()
                        ))
                .toList();
    }

    @Transactional
    public UrlResponse shortenUrl(
            ShortenUrlRequest request) {

        String shortCode;

        do {
            shortCode = Base62Generator.generate(6);
        }
        while (urlRepository.existsByShortCode(shortCode));

        Url url = new Url();
        User currentUser =
                userService.getCurrentUser();

        url.setUser(currentUser);
        url.setLongUrl(request.getLongUrl());
        url.setShortCode(shortCode);

        Url saved = urlRepository.save(url);

        redirectCache.putPositive(
                saved.getShortCode(),
                toCacheEntry(saved));

        String shortUrl =
                baseUrl + "/" +
                saved.getShortCode();

        return new UrlResponse(
                saved.getId(),
                saved.getLongUrl(),
                saved.getShortCode(),
                shortUrl
        );
    }

    public RedirectResolution resolveRedirect(
            String shortCode) {

        Instant now = Instant.now();

        Optional<CachedRedirectEntry> cached =
                redirectCache.get(shortCode);

        if (cached.isPresent()) {
            CachedRedirectEntry entry = cached.get();

            if (entry.isNegative()) {
                throw new UrlNotFoundException(
                        "Short URL not found");
            }

            if (entry.isLinkExpired(now)) {
                redirectCache.evict(shortCode);
                throw new UrlNotFoundException(
                        "Short URL not found");
            }

            clickAnalyticsService.recordClick(shortCode);

            return new RedirectResolution(
                    entry.getLongUrl(),
                    CacheStatus.HIT);
        }

        Url url = urlRepository
                .findByShortCode(shortCode)
                .orElseThrow(() -> {
                    redirectCache.putNegative(shortCode);
                    return new UrlNotFoundException(
                            "Short URL not found");
                });

        if (isExpired(url)) {
            redirectCache.putNegative(shortCode);
            throw new UrlNotFoundException(
                    "Short URL not found");
        }

        redirectCache.putPositive(
                shortCode,
                toCacheEntry(url));

        clickAnalyticsService.recordClick(shortCode);

        return new RedirectResolution(
                url.getLongUrl(),
                CacheStatus.MISS);
    }

    public String getOriginalUrl(String shortCode) {
        return resolveRedirect(shortCode).longUrl();
    }

    @Transactional
    public void deleteByShortCode(String shortCode) {
        urlRepository.findByShortCode(shortCode).ifPresent(url -> {
            urlRepository.delete(url);
            redirectCache.evict(shortCode);
        });
    }

    @Transactional
    public void updateLongUrl(
            String shortCode,
            String newLongUrl) {

        Url url = urlRepository
                .findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "Short URL not found"));

        url.setLongUrl(newLongUrl);
        urlRepository.save(url);
        redirectCache.putPositive(
                shortCode,
                toCacheEntry(url));
    }

    public UrlAnalyticsResponse getAnalytics(
            Long id) {

        Url url = urlRepository
                .findById(id)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "URL not found"));

        return new UrlAnalyticsResponse(
                url.getId(),
                url.getClickCount(),
                url.getCreatedAt(),
                url.getLastAccessed(),
                url.getExpiryDate()
        );
    }

    private static boolean isExpired(Url url) {
        return url.getExpiryDate() != null
                && url.getExpiryDate().isBefore(
                LocalDateTime.now());
    }

    private static CachedRedirectEntry toCacheEntry(Url url) {
        Instant linkExpiresAt = null;
        if (url.getExpiryDate() != null) {
            linkExpiresAt = url.getExpiryDate()
                    .toInstant(ZoneOffset.UTC);
        }

        return CachedRedirectEntry.positive(
                url.getLongUrl(),
                linkExpiresAt);
    }
}
