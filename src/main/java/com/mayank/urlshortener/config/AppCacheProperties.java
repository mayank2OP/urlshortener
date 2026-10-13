package com.mayank.urlshortener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.cache")
public class AppCacheProperties {

    private Duration redirectTtl = Duration.ofHours(1);
    private Duration negativeTtl = Duration.ofSeconds(60);

    public Duration getRedirectTtl() {
        return redirectTtl;
    }

    public void setRedirectTtl(Duration redirectTtl) {
        this.redirectTtl = redirectTtl;
    }

    public Duration getNegativeTtl() {
        return negativeTtl;
    }

    public void setNegativeTtl(Duration negativeTtl) {
        this.negativeTtl = negativeTtl;
    }
}
