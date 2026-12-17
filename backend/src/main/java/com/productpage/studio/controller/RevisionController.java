package com.productpage.studio.controller;

import com.productpage.studio.model.Revision;
import com.productpage.studio.service.RevisionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/revisions")
public class RevisionController {
    private final RevisionService revisionService;

    public RevisionController(RevisionService revisionService) { this.revisionService = revisionService; }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam Long storefrontId, @RequestParam Long productId) {
        return revisionService.history(storefrontId, productId).stream().map(this::toMap).toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable Long id, @RequestParam Long storefrontId) {
        return toMap(revisionService.get(storefrontId, id));
    }

    @PostMapping("/{id}/request-changes")
    public Map<String, Object> requestChanges(@PathVariable Long id, @RequestParam Long storefrontId, @RequestBody Map<String, String> body) {
        Revision rev = revisionService.requestChanges(storefrontId, id, body.get("comment"));
        return toMap(rev);
    }

    @PostMapping("/{id}/publish")
    public Map<String, Object> publish(@PathVariable Long id, @RequestParam Long storefrontId) {
        Revision rev = revisionService.publish(storefrontId, id);
        return toMap(rev);
    }

    private Map<String, Object> toMap(Revision r) {
        return Map.of("id", r.getId(), "productId", r.getProduct().getId(), "revisionNumber", r.getRevisionNumber(),
            "status", r.getStatus(), "author", r.getAuthor().getName(), "submittedAt",
            r.getSubmittedAt() == null ? "" : r.getSubmittedAt().toString(),
            "reviewComment", r.getReviewComment() == null ? "" : r.getReviewComment(),
            "publishedAt", r.getPublishedAt() == null ? "" : r.getPublishedAt().toString());
    }
}
