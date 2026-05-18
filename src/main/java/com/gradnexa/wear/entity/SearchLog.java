// ── SearchLog.java ────────────────────────────────────────────────────────────
package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "search_logs",
        indexes = @Index(name = "idx_search_query", columnList = "query"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SearchLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String query;

    @Builder.Default
    private long count = 1L;
}