package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "loyalty_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoyaltyTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private LoyaltyAccount account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private int points;           // positive = earned, negative = redeemed

    private String description;   // "Earned for order GNX-XXXX"
    private String referenceId;   // orderNumber

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum TransactionType {
        EARNED_PURCHASE,   // points from buying
        EARNED_REVIEW,     // 50 pts for leaving a review
        EARNED_REFERRAL,   // 200 pts when referred user places first order
        EARNED_SIGNUP,     // 100 welcome pts
        REDEEMED,          // spent at checkout
        EXPIRED,           // system expiry
        ADJUSTED           // manual admin adjustment
    }
}