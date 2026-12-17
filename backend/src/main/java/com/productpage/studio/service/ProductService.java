package com.productpage.studio.service;

import com.productpage.studio.model.Product;
import com.productpage.studio.model.Storefront;
import com.productpage.studio.repository.ProductRepository;
import com.productpage.studio.repository.StorefrontRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final StorefrontRepository storefrontRepository;
    private final CurrentUserService currentUserService;

    public ProductService(ProductRepository productRepository, StorefrontRepository storefrontRepository, CurrentUserService currentUserService) {
        this.productRepository = productRepository;
        this.storefrontRepository = storefrontRepository;
        this.currentUserService = currentUserService;
    }

    public List<Product> list(Long storefrontId, String q) {
        currentUserService.membershipFor(storefrontId);
        List<Product> products = productRepository.findByStorefront_Id(storefrontId);
        if (q != null && !q.isBlank()) {
            String lower = q.toLowerCase();
            products = products.stream().filter(p -> p.getName().toLowerCase().contains(lower) || p.getSlug().toLowerCase().contains(lower)).toList();
        }
        return products;
    }

    public Product get(Long storefrontId, Long productId) {
        currentUserService.membershipFor(storefrontId);
        return productRepository.findByIdAndStorefront_Id(productId, storefrontId)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    public Product create(Long storefrontId, String slug, String name) {
        currentUserService.membershipFor(storefrontId);
        // editors or publishers can create
        Storefront sf = storefrontRepository.findById(storefrontId).orElseThrow();
        Product p = Product.builder().storefront(sf).slug(slug).name(name).build();
        return productRepository.save(p);
    }

    public Product updateActiveRevision(Long productId, Long revisionId) {
        Product p = productRepository.findById(productId).orElseThrow();
        p.setActiveRevisionId(revisionId);
        p.setUpdatedAt(java.time.LocalDateTime.now());
        return productRepository.save(p);
    }
}
