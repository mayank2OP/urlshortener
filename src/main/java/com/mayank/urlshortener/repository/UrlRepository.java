package com.mayank.urlshortener.repository;

import com.mayank.urlshortener.entity.Url;
import org.springframework.data.jpa.repository.JpaRepository;
import com.mayank.urlshortener.entity.User;
import java.util.List;
import java.util.Optional;

public interface UrlRepository
        extends JpaRepository<Url, Long> {

    Optional<Url> findByShortCode(String shortCode);
    List<Url> findByUser(User user);

    boolean existsByShortCode(String shortCode);
}