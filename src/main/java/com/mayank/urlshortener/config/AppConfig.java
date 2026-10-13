package com.mayank.urlshortener.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        AppCacheProperties.class,
        AppRateLimitProperties.class,
        AppProxyProperties.class,
        AppRedisProperties.class
})
public class AppConfig {
}
