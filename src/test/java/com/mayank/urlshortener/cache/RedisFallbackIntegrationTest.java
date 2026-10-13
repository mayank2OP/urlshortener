package com.mayank.urlshortener.cache;

import com.mayank.urlshortener.entity.Url;
import com.mayank.urlshortener.entity.User;
import com.mayank.urlshortener.repository.UrlRepository;
import com.mayank.urlshortener.repository.UserRepository;
import com.mayank.urlshortener.service.ClickAnalyticsService;
import com.mayank.urlshortener.service.UrlService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class RedisFallbackIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("linkforge")
                    .withUsername("linkforge")
                    .withPassword("linkforge");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("app.redis.enabled", () -> "true");
        registry.add("spring.data.redis.host", () -> "127.0.0.1");
        registry.add("spring.data.redis.port", () -> "6399");
        registry.add("spring.data.redis.timeout", () -> "500ms");
    }

    @MockBean
    ClickAnalyticsService clickAnalyticsService;

    @Autowired
    UrlService urlService;

    @Autowired
    UrlRepository urlRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        urlRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setName("Fallback");
        user.setEmail("fallback@example.com");
        user.setPassword(passwordEncoder.encode("password"));
        userRepository.save(user);

        Url url = new Url();
        url.setUser(user);
        url.setShortCode("fb9999");
        url.setLongUrl("https://example.com/fallback");
        urlRepository.save(url);
    }

    @Test
    void redirectStillWorksWhenRedisUnreachable() {
        var resolution = urlService.resolveRedirect("fb9999");
        assertThat(resolution.longUrl())
                .isEqualTo("https://example.com/fallback");
        assertThat(resolution.cacheStatus()).isEqualTo(CacheStatus.MISS);
    }
}
