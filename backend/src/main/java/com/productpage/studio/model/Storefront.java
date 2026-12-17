package com.productpage.studio.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "storefronts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Storefront {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String slug;
    @Column(nullable = false)
    private String name;
}
