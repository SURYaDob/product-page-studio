package com.productpage.studio.repository;

import com.productpage.studio.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStorefront_Id(Long storefrontId);
    Optional<Product> findByStorefront_IdAndSlug(Long storefrontId, String slug);
    Optional<Product> findByIdAndStorefront_Id(Long id, Long storefrontId);
}
