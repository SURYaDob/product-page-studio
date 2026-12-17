package com.productpage.studio.controller;

import com.productpage.studio.model.Storefront;
import com.productpage.studio.service.StorefrontService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/storefronts")
public class StorefrontController {
    private final StorefrontService storefrontService;

    public StorefrontController(StorefrontService storefrontService) { this.storefrontService = storefrontService; }

    @GetMapping
    public List<Map<String, Object>> list() {
        return storefrontService.myStorefronts().stream()
            .map(s -> Map.<String, Object>of("id", s.getId(), "slug", s.getSlug(), "name", s.getName()))
            .toList();
    }
}
