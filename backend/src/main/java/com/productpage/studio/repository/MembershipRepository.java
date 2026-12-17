package com.productpage.studio.repository;

import com.productpage.studio.model.StorefrontMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<StorefrontMembership, Long> {
    List<StorefrontMembership> findByUser_Id(Long userId);
    Optional<StorefrontMembership> findByUser_IdAndStorefront_Id(Long userId, Long storefrontId);
}
