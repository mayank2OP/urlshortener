package com.mayank.urlshortener.support;

import com.redis.testcontainers.RedisContainer;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
public abstract class IntegrationTestBase {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("linkforge")
                    .withUsername("linkforge")
                    .withPassword("linkforge");

    @Container
    static RedisContainer redis =
            new RedisContainer(
                    RedisContainer.DEFAULT_IMAGE_NAME);

    @DynamicPropertySource
    static void registerProperties(
            DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                postgres::getJdbcUrl);
        registry.add(
                "spring.datasource.username",
                postgres::getUsername);
        registry.add(
                "spring.datasource.password",
                postgres::getPassword);

        registry.add("app.redis.enabled", () -> "true");
        registry.add(
                "spring.data.redis.host",
                redis::getHost);
        registry.add(
                "spring.data.redis.port",
                () -> redis.getMappedPort(6379));
        registry.add("spring.data.redis.ssl.enabled", () -> "false");

        registry.add(
                "spring.jpa.properties.hibernate.generate_statistics",
                () -> "true");

        registry.add(
                "app.rate-limit.redirect-per-ip-per-minute",
                () -> "1000");
        registry.add(
                "app.rate-limit.auth-per-ip-per-minute",
                () -> "5");
    }
}
