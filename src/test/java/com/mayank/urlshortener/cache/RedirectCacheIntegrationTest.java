package com.mayank.urlshortener.cache;

import com.mayank.urlshortener.entity.Url;
import com.mayank.urlshortener.entity.User;
import com.mayank.urlshortener.repository.UrlRepository;
import com.mayank.urlshortener.repository.UserRepository;
import com.mayank.urlshortener.service.ClickAnalyticsService;
import com.mayank.urlshortener.service.UrlService;
import com.mayank.urlshortener.support.IntegrationTestBase;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
class RedirectCacheIntegrationTest extends IntegrationTestBase {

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

    @Autowired
    EntityManager entityManager;

    private String shortCode;

    @BeforeEach
    void setUp() {
        urlRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setName("Test");
        user.setEmail("cache-test@example.com");
        user.setPassword(
                passwordEncoder.encode("password"));
        userRepository.save(user);

        Url url = new Url();
        url.setUser(user);
        url.setShortCode("abc123");
        url.setLongUrl("https://example.com/target");
        urlRepository.save(url);
        shortCode = url.getShortCode();

        entityManager.flush();
        clearStats();
    }

    @Test
    void cacheMissThenHitAvoidsSecondSelect() {
        var first = urlService.resolveRedirect(shortCode);
        assertThat(first.cacheStatus()).isEqualTo(CacheStatus.MISS);

        clearStats();
        long queriesBefore = queryCount();

        var second = urlService.resolveRedirect(shortCode);
        assertThat(second.cacheStatus()).isEqualTo(CacheStatus.HIT);

        long queriesAfter = queryCount();
        assertThat(queriesAfter - queriesBefore).isZero();
    }

    @Test
    void negativeCachePreventsRepeatLookups() {
        clearStats();

        assertThatThrownBy(() ->
                urlService.resolveRedirect("missing99"))
                .isInstanceOf(
                        com.mayank.urlshortener.exception.UrlNotFoundException.class);

        long afterMiss = queryCount();

        assertThatThrownBy(() ->
                urlService.resolveRedirect("missing99"))
                .isInstanceOf(
                        com.mayank.urlshortener.exception.UrlNotFoundException.class);

        assertThat(queryCount()).isEqualTo(afterMiss);
    }

    @Test
    void evictOnDelete() {
        urlService.resolveRedirect(shortCode);

        urlService.deleteByShortCode(shortCode);

        assertThatThrownBy(() ->
                urlService.resolveRedirect(shortCode))
                .isInstanceOf(
                        com.mayank.urlshortener.exception.UrlNotFoundException.class);
    }

    @Test
    void updateRefreshesCache() {
        urlService.resolveRedirect(shortCode);

        urlService.updateLongUrl(
                shortCode,
                "https://example.com/new");

        var resolved = urlService.resolveRedirect(shortCode);
        assertThat(resolved.longUrl())
                .isEqualTo("https://example.com/new");
        assertThat(resolved.cacheStatus()).isEqualTo(CacheStatus.HIT);
    }

    private void clearStats() {
        Session session = entityManager.unwrap(Session.class);
        session.getSessionFactory()
                .getStatistics()
                .clear();
    }

    private long queryCount() {
        Statistics stats = entityManager.unwrap(Session.class)
                .getSessionFactory()
                .getStatistics();
        return stats.getQueryExecutionCount();
    }
}
