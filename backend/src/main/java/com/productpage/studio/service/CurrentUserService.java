package com.productpage.studio.service;

import com.productpage.studio.model.StorefrontMembership;
import com.productpage.studio.model.User;
import com.productpage.studio.repository.MembershipRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CurrentUserService {
    private final MembershipRepository membershipRepository;

    public CurrentUserService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    public User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User)) {
            throw new IllegalStateException("Not authenticated");
        }
        return (User) auth.getPrincipal();
    }

    public List<StorefrontMembership> memberships() {
        return membershipRepository.findByUser_Id(currentUser().getId());
    }

    public StorefrontMembership membershipFor(Long storefrontId) {
        return membershipRepository.findByUser_IdAndStorefront_Id(currentUser().getId(), storefrontId)
            .orElseThrow(() -> new SecurityException("No access to storefront"));
    }

    public void requireEditor(Long storefrontId) {
        var m = membershipFor(storefrontId);
        if (!m.getRole().equals("EDITOR") && !m.getRole().equals("PUBLISHER")) {
            throw new SecurityException("Editor access required");
        }
    }

    public void requirePublisher(Long storefrontId) {
        var m = membershipFor(storefrontId);
        if (!m.getRole().equals("PUBLISHER")) {
            throw new SecurityException("Publisher access required");
        }
    }
}
