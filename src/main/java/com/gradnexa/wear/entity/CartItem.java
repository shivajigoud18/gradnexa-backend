package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cart_items")
// FIX: Removed unique constraint on (user_id, product_id, size, color)
// because custom design orders need multiple entries with the same
// product+size+color but different customImageUrl. The uniqueness is
// now enforced in CartService logic instead.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private String size;
    private String color;
    private int quantity;

    // Custom print fields
    @Column(length = 1000)
    private String customImageUrl;

    private String customPlacement;

    @Column(length = 500)
    private String customInstructions;
}