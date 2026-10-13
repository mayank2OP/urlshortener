package com.mayank.urlshortener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public class AppRateLimitProperties {

    private int redirectPerIpPerMinute = 100;
    private int apiPerUserPerMinute = 20;
    private int authPerIpPerMinute = 10;
    private boolean failOpen = true;

    public int getRedirectPerIpPerMinute() {
        return redirectPerIpPerMinute;
    }

    public void setRedirectPerIpPerMinute(int redirectPerIpPerMinute) {
        this.redirectPerIpPerMinute = redirectPerIpPerMinute;
    }

    public int getApiPerUserPerMinute() {
        return apiPerUserPerMinute;
    }

    public void setApiPerUserPerMinute(int apiPerUserPerMinute) {
        this.apiPerUserPerMinute = apiPerUserPerMinute;
    }

    public int getAuthPerIpPerMinute() {
        return authPerIpPerMinute;
    }

    public void setAuthPerIpPerMinute(int authPerIpPerMinute) {
        this.authPerIpPerMinute = authPerIpPerMinute;
    }

    public boolean isFailOpen() {
        return failOpen;
    }

    public void setFailOpen(boolean failOpen) {
        this.failOpen = failOpen;
    }
}
