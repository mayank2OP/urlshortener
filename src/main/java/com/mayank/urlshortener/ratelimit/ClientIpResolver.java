package com.mayank.urlshortener.ratelimit;

import com.mayank.urlshortener.config.AppProxyProperties;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class ClientIpResolver {

    private final AppProxyProperties proxyProperties;

    public ClientIpResolver(AppProxyProperties proxyProperties) {
        this.proxyProperties = proxyProperties;
    }

    public String resolve(HttpServletRequest request) {
        if (!proxyProperties.isTrustForwardedHeaders()) {
            return request.getRemoteAddr();
        }

        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String first = forwarded.split(",")[0].trim();
            if (!first.isEmpty()) {
                return first;
            }
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }

        return request.getRemoteAddr();
    }
}
