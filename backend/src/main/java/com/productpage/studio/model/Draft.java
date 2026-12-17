package com.productpage.studio.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "drafts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Draft {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;
    @Lob
    @Column(name = "content_json", nullable = false)
    private String contentJson;
    @Column(name = "schema_version", nullable = false)
    private int schemaVersion = 1;
    @Version
    private Long version;
    @Builder.Default
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "updated_by", nullable = false)
    private User updatedBy;
}
