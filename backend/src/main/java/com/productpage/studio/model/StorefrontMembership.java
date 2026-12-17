package com.productpage.studio.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "storefront_memberships")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StorefrontMembership {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "storefront_id", nullable = false)
    private Storefront storefront;
    @Column(nullable = false)
    private String role; // EDITOR or PUBLISHER
}
