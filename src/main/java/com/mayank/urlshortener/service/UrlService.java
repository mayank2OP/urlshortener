package com.mayank.urlshortener.service;

import com.mayank.urlshortener.dto.ShortenUrlRequest;
import com.mayank.urlshortener.dto.UrlAnalyticsResponse;
import com.mayank.urlshortener.dto.UrlResponse;
import com.mayank.urlshortener.entity.Url;
import com.mayank.urlshortener.exception.UrlNotFoundException;
import com.mayank.urlshortener.repository.UrlRepository;
import com.mayank.urlshortener.util.Base62Generator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.mayank.urlshortener.entity.User;
import java.util.List;
import com.mayank.urlshortener.dto.MyUrlResponse;

import java.time.LocalDateTime;

@Service
public class UrlService {

    @Value("${app.base-url}")
    private String baseUrl;
    
    private final UserService userService;

    private final UrlRepository urlRepository;

    public UrlService(
            UrlRepository urlRepository,
            UserService userService) {

        this.urlRepository = urlRepository;
        this.userService = userService;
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

    public String getOriginalUrl(
            String shortCode) {

        Url url = urlRepository
                .findByShortCode(shortCode)
                .orElseThrow(() ->
                        new UrlNotFoundException(
                                "Short URL not found"));

        url.setClickCount(
                url.getClickCount() + 1
        );

        url.setLastAccessed(
                LocalDateTime.now()
        );

        urlRepository.save(url);

        return url.getLongUrl();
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
}