package com.mayank.urlshortener.ratelimit;

import com.mayank.urlshortener.config.AppRateLimitProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> RESERVED_SINGLE_SEGMENT =
            Set.of(
                    "health",
                    "register",
                    "dashboard",
                    "swagger-ui",
                    "v3",
                    "api",
                    "auth",
                    "css",
                    "js",
                    "favicon.ico");

    private final RedisRateLimiter rateLimiter;
    private final ClientIpResolver clientIpResolver;
    private final AppRateLimitProperties properties;

    public RateLimitFilter(
            RedisRateLimiter rateLimiter,
            ClientIpResolver clientIpResolver,
            AppRateLimitProperties properties) {

        this.rateLimiter = rateLimiter;
        this.clientIpResolver = clientIpResolver;
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        RateLimitDecision decision = null;

        if (isAuthPath(path)) {
            String ip = clientIpResolver.resolve(request);
            decision = rateLimiter.check(
                    "auth:ip:" + ip,
                    properties.getAuthPerIpPerMinute());
        } else if (path.startsWith("/api/url/shorten")
                && "POST".equalsIgnoreCase(request.getMethod())) {

            String principal = resolveUserKey();
            decision = rateLimiter.check(
                    "api:user:" + principal,
                    properties.getApiPerUserPerMinute());
        } else if (isPublicRedirect(request)) {
            String ip = clientIpResolver.resolve(request);
            decision = rateLimiter.check(
                    "redirect:ip:" + ip,
                    properties.getRedirectPerIpPerMinute());
        }

        if (decision != null) {
            response.setHeader(
                    "X-RateLimit-Limit",
                    String.valueOf(decision.limit()));

            response.setHeader(
                    "X-RateLimit-Remaining",
                    String.valueOf(decision.remaining()));

            if (!decision.allowed()) {
                response.setStatus(429);
                response.setHeader(
                        "Retry-After",
                        String.valueOf(decision.retryAfterSeconds()));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAuthPath(String path) {
        return path.equals("/auth/login")
                || path.equals("/auth/register");
    }

    private boolean isPublicRedirect(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }

        String path = request.getRequestURI();
        if (!path.startsWith("/") || path.contains("//")) {
            return false;
        }

        String segment = path.substring(1);
        if (segment.isEmpty() || segment.contains("/")) {
            return false;
        }

        return !RESERVED_SINGLE_SEGMENT.contains(segment);
    }

    private String resolveUserKey() {
        Authentication auth =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (auth != null
                && auth.isAuthenticated()
                && auth.getPrincipal() != null) {

            return auth.getName();
        }

        return "anonymous";
    }
}
