package com.mayank.urlshortener.service;

import com.mayank.urlshortener.repository.UrlRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ClickAnalyticsService {

    private static final Logger log =
            LoggerFactory.getLogger(ClickAnalyticsService.class);

    private final UrlRepository urlRepository;

    public ClickAnalyticsService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Async
    @Transactional
    public void recordClick(String shortCode) {
        try {
            urlRepository.incrementClickCount(
                    shortCode,
                    LocalDateTime.now());
        } catch (Exception ex) {
            log.warn(
                    "Async click recording failed for {}: {}",
                    shortCode,
                    ex.getMessage());
        }
    }
}
