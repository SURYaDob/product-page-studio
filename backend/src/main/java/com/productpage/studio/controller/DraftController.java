package com.productpage.studio.controller;

import com.productpage.studio.model.Draft;
import com.productpage.studio.service.DraftService;
import com.productpage.studio.service.RevisionService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/drafts")
public class DraftController {
    private final DraftService draftService;
    private final RevisionService revisionService;

    public DraftController(DraftService draftService, RevisionService revisionService) {
        this.draftService = draftService;
        this.revisionService = revisionService;
    }

    @GetMapping
    public Map<String, Object> get(@RequestParam Long storefrontId, @RequestParam Long productId) {
        Draft d = draftService.getOrCreate(storefrontId, productId);
        return Map.of("productId", productId, "contentJson", d.getContentJson(), "schemaVersion", d.getSchemaVersion(),
            "version", d.getVersion(), "updatedAt", d.getUpdatedAt().toString());
    }

    @PutMapping
    public Map<String, Object> save(@RequestParam Long storefrontId, @RequestParam Long productId,
                                    @RequestBody Map<String, Object> body) {
        String contentJson = (String) body.get("contentJson");
        int schemaVersion = ((Number) body.getOrDefault("schemaVersion", 1)).intValue();
        Long version = body.get("version") == null ? null : ((Number) body.get("version")).longValue();
        Draft d = draftService.save(storefrontId, productId, contentJson, schemaVersion, version);
        return Map.of("productId", productId, "contentJson", d.getContentJson(), "schemaVersion", d.getSchemaVersion(),
            "version", d.getVersion(), "updatedAt", d.getUpdatedAt().toString());
    }

    @PostMapping("/submit")
    public Map<String, Object> submit(@RequestParam Long storefrontId, @RequestParam Long productId) {
        var rev = revisionService.submit(storefrontId, productId);
        return Map.of("id", rev.getId(), "revisionNumber", rev.getRevisionNumber(), "status", rev.getStatus());
    }

    @GetMapping("/preview")
    public Map<String, Object> preview(@RequestParam Long storefrontId, @RequestParam Long productId,
                                       @RequestParam(required = false) Long revisionId) {
        String content = revisionService.previewContent(storefrontId, productId, revisionId);
        return Map.of("contentJson", content);
    }
}
