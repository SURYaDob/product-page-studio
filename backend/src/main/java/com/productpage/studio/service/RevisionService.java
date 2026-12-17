package com.productpage.studio.service;

import com.productpage.studio.model.*;
import com.productpage.studio.repository.*;
import com.productpage.studio.validation.BlockValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RevisionService {
    private final RevisionRepository revisionRepository;
    private final DraftRepository draftRepository;
    private final ProductRepository productRepository;
    private final PublicationEventRepository publicationEventRepository;
    private final CurrentUserService currentUserService;
    private final BlockValidator blockValidator;

    public RevisionService(RevisionRepository revisionRepository, DraftRepository draftRepository,
                           ProductRepository productRepository, PublicationEventRepository publicationEventRepository,
                           CurrentUserService currentUserService, BlockValidator blockValidator) {
        this.revisionRepository = revisionRepository;
        this.draftRepository = draftRepository;
        this.productRepository = productRepository;
        this.publicationEventRepository = publicationEventRepository;
        this.currentUserService = currentUserService;
        this.blockValidator = blockValidator;
    }

    @Transactional
    public Revision submit(Long storefrontId, Long productId) {
        currentUserService.requireEditor(storefrontId);
        Product product = productRepository.findByIdAndStorefront_Id(productId, storefrontId).orElseThrow();
        Draft draft = draftRepository.findByProduct_Id(productId).orElseThrow(() -> new IllegalArgumentException("Draft not found"));
        blockValidator.validate(draft.getContentJson());
        int next = revisionRepository.findTopByProduct_IdOrderByRevisionNumberDesc(productId)
            .map(r -> r.getRevisionNumber() + 1).orElse(1);
        Revision rev = Revision.builder()
            .product(product)
            .revisionNumber(next)
            .contentJson(draft.getContentJson())
            .schemaVersion(draft.getSchemaVersion())
            .status("SUBMITTED")
            .author(currentUserService.currentUser())
            .submittedAt(LocalDateTime.now())
            .build();
        return revisionRepository.save(rev);
    }

    @Transactional
    public Revision requestChanges(Long storefrontId, Long revisionId, String comment) {
        currentUserService.requirePublisher(storefrontId);
        Revision rev = revisionRepository.findById(revisionId).orElseThrow();
        if (!rev.getProduct().getStorefront().getId().equals(storefrontId)) throw new SecurityException("Wrong storefront");
        rev.setStatus("CHANGES_REQUESTED");
        rev.setReviewedBy(currentUserService.currentUser());
        rev.setReviewedAt(LocalDateTime.now());
        rev.setReviewComment(comment);
        return revisionRepository.save(rev);
    }

    @Transactional
    public Revision publish(Long storefrontId, Long revisionId) {
        currentUserService.requirePublisher(storefrontId);
        Revision rev = revisionRepository.findById(revisionId).orElseThrow();
        if (!rev.getProduct().getStorefront().getId().equals(storefrontId)) throw new SecurityException("Wrong storefront");
        if (!rev.getStatus().equals("SUBMITTED") && !rev.getStatus().equals("CHANGES_REQUESTED")) {
            // allow publish from submitted or after changes? require submitted/resubmitted; treat CHANGES_REQUESTED as not publishable
        }
        // allow publish if SUBMITTED
        if (!rev.getStatus().equals("SUBMITTED")) {
            throw new IllegalStateException("Revision is not submitted");
        }
        rev.setStatus("PUBLISHED");
        rev.setPublishedAt(LocalDateTime.now());
        rev.setPublishedBy(currentUserService.currentUser());
        revisionRepository.save(rev);
        Product product = rev.getProduct();
        product.setActiveRevisionId(rev.getId());
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        PublicationEvent ev = PublicationEvent.builder()
            .product(product).revision(rev).actor(currentUserService.currentUser()).action("PUBLISH").build();
        publicationEventRepository.save(ev);
        return rev;
    }

    @Transactional
    public Revision rollback(Long storefrontId, Long productId, Long targetRevisionId) {
        currentUserService.requirePublisher(storefrontId);
        Product product = productRepository.findByIdAndStorefront_Id(productId, storefrontId).orElseThrow();
        Revision target = revisionRepository.findByIdAndProduct_Id(targetRevisionId, productId).orElseThrow();
        if (!target.getStatus().equals("PUBLISHED")) throw new IllegalStateException("Target not published");
        product.setActiveRevisionId(target.getId());
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);
        PublicationEvent ev = PublicationEvent.builder()
            .product(product).revision(target).actor(currentUserService.currentUser()).action("ROLLBACK").build();
        publicationEventRepository.save(ev);
        return target;
    }

    public List<Revision> history(Long storefrontId, Long productId) {
        currentUserService.membershipFor(storefrontId);
        productRepository.findByIdAndStorefront_Id(productId, storefrontId).orElseThrow();
        return revisionRepository.findByProduct_IdOrderByRevisionNumberDesc(productId);
    }

    public Revision get(Long storefrontId, Long revisionId) {
        currentUserService.membershipFor(storefrontId);
        Revision rev = revisionRepository.findById(revisionId).orElseThrow();
        if (!rev.getProduct().getStorefront().getId().equals(storefrontId)) throw new SecurityException("Wrong storefront");
        return rev;
    }

    public String previewContent(Long storefrontId, Long productId, Long revisionId) {
        currentUserService.membershipFor(storefrontId);
        if (revisionId != null) {
            Revision rev = get(storefrontId, revisionId);
            return rev.getContentJson();
        }
        Draft draft = draftRepository.findByProduct_Id(productId).orElseThrow();
        return draft.getContentJson();
    }
}
