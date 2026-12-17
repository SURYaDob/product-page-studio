package com.productpage.studio.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "revisions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Revision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    @Column(name = "revision_number", nullable = false)
    private int revisionNumber;
    @Lob
    @Column(name = "content_json", nullable = false)
    private String contentJson;
    @Column(name = "schema_version", nullable = false)
    private int schemaVersion = 1;
    @Column(nullable = false)
    private String status; // SUBMITTED, CHANGES_REQUESTED, PUBLISHED, ARCHIVED
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "author_id", nullable = false)
    private User author;
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
    @Column(name = "review_comment", length = 1000)
    private String reviewComment;
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "published_by")
    private User publishedBy;
}
