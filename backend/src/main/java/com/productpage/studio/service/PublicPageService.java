package com.productpage.studio.service;

import com.productpage.studio.model.Product;
import com.productpage.studio.model.Revision;
import com.productpage.studio.repository.ProductRepository;
import com.productpage.studio.repository.RevisionRepository;
import com.productpage.studio.repository.StorefrontRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PublicPageService {
    private final StorefrontRepository storefrontRepository;
    private final ProductRepository productRepository;
    private final RevisionRepository revisionRepository;

    public PublicPageService(StorefrontRepository storefrontRepository, ProductRepository productRepository, RevisionRepository revisionRepository) {
        this.storefrontRepository = storefrontRepository;
        this.productRepository = productRepository;
        this.revisionRepository = revisionRepository;
    }

    public record PublicPage(String storefront, String product, String contentJson, int schemaVersion) {}

    public PublicPage get(String storefrontSlug, String productSlug) {
        var sf = storefrontRepository.findBySlug(storefrontSlug).orElseThrow(() -> new IllegalArgumentException("Storefront not found"));
        Product p = productRepository.findByStorefront_IdAndSlug(sf.getId(), productSlug).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (p.getActiveRevisionId() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No published page");
        Revision rev = revisionRepository.findById(p.getActiveRevisionId()).orElseThrow();
        return new PublicPage(sf.getSlug(), p.getSlug(), rev.getContentJson(), rev.getSchemaVersion());
    }
}
