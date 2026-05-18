package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    private Long productId;
    private String productName;
    private String productImage;
    private String size;
    private String color;
    private int quantity;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 10, scale = 2)
    private BigDecimal total;

    // ── Custom print fields ──────────────────────────
    @Column(length = 1000)
    private String customImageUrl;       // Customer's design — admin downloads this to print

    private String customPlacement;      // FRONT / BACK / LEFT_CHEST

    @Column(length = 500)
    private String customInstructions;   // e.g. "make it slightly larger", "center it"

    private Boolean designDownloaded;    // Admin marks true after downloading for print
}