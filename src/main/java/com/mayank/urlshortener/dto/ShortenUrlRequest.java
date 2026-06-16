package com.mayank.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShortenUrlRequest {

    @NotBlank(message = "URL is required")
    @Pattern(
            regexp = "^(https?|ftp)://.*$",
            message = "Invalid URL"
    )
    private String longUrl;
}