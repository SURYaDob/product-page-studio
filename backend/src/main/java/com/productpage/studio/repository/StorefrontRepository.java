package com.productpage.studio.repository;

import com.productpage.studio.model.Storefront;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StorefrontRepository extends JpaRepository<Storefront, Long> {
    Optional<Storefront> findBySlug(String slug);
}
