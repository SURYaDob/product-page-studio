package com.productpage.studio.controller;

import com.productpage.studio.model.Product;
import com.productpage.studio.service.ProductService;
import com.productpage.studio.service.RevisionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final RevisionService revisionService;

    public ProductController(ProductService productService, RevisionService revisionService) {
        this.productService = productService;
        this.revisionService = revisionService;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam Long storefrontId, @RequestParam(required = false) String q) {
        return productService.list(storefrontId, q).stream().map(this::toMap).toList();
    }

    @PostMapping
    public Map<String, Object> create(@RequestBody Map<String, Object> body) {
        Long storefrontId = ((Number) body.get("storefrontId")).longValue();
        String slug = (String) body.get("slug");
        String name = (String) body.get("name");
        Product p = productService.create(storefrontId, slug, name);
        return toMap(p);
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable Long id, @RequestParam Long storefrontId) {
        return toMap(productService.get(storefrontId, id));
    }

    @PostMapping("/{id}/rollback")
    public Map<String, Object> rollback(@PathVariable Long id, @RequestParam Long storefrontId, @RequestBody Map<String, Object> body) {
        Long target = ((Number) body.get("targetRevisionId")).longValue();
        revisionService.rollback(storefrontId, id, target);
        return Map.of("status", "ok");
    }

    private Map<String, Object> toMap(Product p) {
        return Map.of("id", p.getId(), "storefrontId", p.getStorefront().getId(), "slug", p.getSlug(),
            "name", p.getName(), "activeRevisionId", p.getActiveRevisionId() == null ? "" : p.getActiveRevisionId());
    }
}
