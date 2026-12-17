package com.productpage.studio.service;

import com.productpage.studio.model.Storefront;
import com.productpage.studio.model.StorefrontMembership;
import com.productpage.studio.repository.StorefrontRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StorefrontService {
    private final StorefrontRepository storefrontRepository;
    private final CurrentUserService currentUserService;

    public StorefrontService(StorefrontRepository storefrontRepository, CurrentUserService currentUserService) {
        this.storefrontRepository = storefrontRepository;
        this.currentUserService = currentUserService;
    }

    public List<Storefront> myStorefronts() {
        return currentUserService.memberships().stream().map(StorefrontMembership::getStorefront).toList();
    }

    public Storefront get(Long id) {
        Storefront sf = storefrontRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Storefront not found"));
        currentUserService.membershipFor(id);
        return sf;
    }
}
