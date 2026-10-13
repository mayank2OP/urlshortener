package com.mayank.urlshortener.repository;

import com.mayank.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import com.mayank.urlshortener.entity.User;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UrlRepository
        extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);
    List<Url> findByUser(User user);

    boolean existsByShortCode(String shortCode);

    @Modifying
    @Query("""
            UPDATE Url u
            SET u.clickCount = u.clickCount + 1,
                u.lastAccessed = :accessedAt
            WHERE u.shortCode = :shortCode
            """)
    int incrementClickCount(
            @Param("shortCode") String shortCode,
            @Param("accessedAt") LocalDateTime accessedAt);
}