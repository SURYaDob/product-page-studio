package com.productpage.studio.controller;

import com.productpage.studio.service.PublicPageService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final PublicPageService publicPageService;

    public PublicController(PublicPageService publicPageService) { this.publicPageService = publicPageService; }

    @GetMapping("/{storefrontSlug}/{productSlug}")
    public Map<String, Object> get(@PathVariable String storefrontSlug, @PathVariable String productSlug) {
        var page = publicPageService.get(storefrontSlug, productSlug);
        return Map.of("storefront", page.storefront(), "product", page.product(),
            "contentJson", page.contentJson(), "schemaVersion", page.schemaVersion());
    }
}
