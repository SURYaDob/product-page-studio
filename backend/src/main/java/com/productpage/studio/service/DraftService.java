package com.productpage.studio.service;

import com.productpage.studio.model.Draft;
import com.productpage.studio.model.Product;
import com.productpage.studio.model.User;
import com.productpage.studio.repository.DraftRepository;
import com.productpage.studio.validation.BlockValidator;
import jakarta.persistence.OptimisticLockException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DraftService {
    private final DraftRepository draftRepository;
    private final ProductService productService;
    private final CurrentUserService currentUserService;
    private final BlockValidator blockValidator;

    public DraftService(DraftRepository draftRepository, ProductService productService,
                        CurrentUserService currentUserService, BlockValidator blockValidator) {
        this.draftRepository = draftRepository;
        this.productService = productService;
        this.currentUserService = currentUserService;
        this.blockValidator = blockValidator;
    }

    @Transactional
    public Draft getOrCreate(Long storefrontId, Long productId) {
        currentUserService.requireEditor(storefrontId);
        productService.get(storefrontId, productId);
        return draftRepository.findByProduct_Id(productId).orElseGet(() -> {
            Product p = productService.get(storefrontId, productId);
            User u = currentUserService.currentUser();
            Draft d = Draft.builder().product(p).contentJson("[]").schemaVersion(1).updatedBy(u).build();
            return draftRepository.save(d);
        });
    }

    @Transactional
    public Draft save(Long storefrontId, Long productId, String contentJson, int schemaVersion, Long expectedVersion) {
        currentUserService.requireEditor(storefrontId);
        productService.get(storefrontId, productId);
        blockValidator.validate(contentJson);
        Draft draft = draftRepository.findByProduct_Id(productId).orElseThrow(() -> new IllegalArgumentException("Draft not found"));
        if (expectedVersion != null && !expectedVersion.equals(draft.getVersion())) {
            throw new IllegalStateException("Stale draft: reload latest version");
        }
        draft.setContentJson(contentJson);
        draft.setSchemaVersion(schemaVersion);
        draft.setUpdatedAt(LocalDateTime.now());
        draft.setUpdatedBy(currentUserService.currentUser());
        try {
            return draftRepository.saveAndFlush(draft);
        } catch (OptimisticLockException e) {
            throw new IllegalStateException("Stale draft: reload latest version");
        }
    }
}
