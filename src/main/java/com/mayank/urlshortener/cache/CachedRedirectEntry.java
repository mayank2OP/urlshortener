package com.mayank.urlshortener.cache;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CachedRedirectEntry {

    private String longUrl;
    private boolean negative;
    private Instant linkExpiresAt;

    public CachedRedirectEntry() {
    }

    public static CachedRedirectEntry positive(
            String longUrl,
            Instant linkExpiresAt) {

        CachedRedirectEntry entry = new CachedRedirectEntry();
        entry.longUrl = longUrl;
        entry.negative = false;
        entry.linkExpiresAt = linkExpiresAt;
        return entry;
    }

    public static CachedRedirectEntry negativeMarker() {
        CachedRedirectEntry entry = new CachedRedirectEntry();
        entry.negative = true;
        return entry;
    }

    public String getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(String longUrl) {
        this.longUrl = longUrl;
    }

    public boolean isNegative() {
        return negative;
    }

    public void setNegative(boolean negative) {
        this.negative = negative;
    }

    public Instant getLinkExpiresAt() {
        return linkExpiresAt;
    }

    public void setLinkExpiresAt(Instant linkExpiresAt) {
        this.linkExpiresAt = linkExpiresAt;
    }

    public boolean isLinkExpired(Instant now) {
        return linkExpiresAt != null && linkExpiresAt.isBefore(now);
    }
}
