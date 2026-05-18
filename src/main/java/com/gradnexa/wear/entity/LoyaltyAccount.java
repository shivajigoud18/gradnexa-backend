package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * One loyalty account per user.
 * Points are earned on purchase, redeemed at checkout.
 * Tier upgrades automatically based on lifetime points.
 */
@Entity
@Table(name = "loyalty_accounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoyaltyAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Builder.Default
    private int currentPoints = 0;

    @Builder.Default
    private int lifetimePoints = 0;   // never decrements — used for tier

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private LoyaltyTier tier = LoyaltyTier.BRONZE;

    @Builder.Default
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoyaltyTransaction> transactions = new ArrayList<>();

    @CreationTimestamp private LocalDateTime createdAt;
    @UpdateTimestamp  private LocalDateTime updatedAt;

    // Auto-recalculate tier based on lifetime points
    public void recalculateTier() {
        if      (lifetimePoints >= 10000) this.tier = LoyaltyTier.DIAMOND;
        else if (lifetimePoints >= 5000)  this.tier = LoyaltyTier.PLATINUM;
        else if (lifetimePoints >= 2000)  this.tier = LoyaltyTier.GOLD;
        else if (lifetimePoints >= 500)   this.tier = LoyaltyTier.SILVER;
        else                               this.tier = LoyaltyTier.BRONZE;
    }

    public enum LoyaltyTier {
        BRONZE, SILVER, GOLD, PLATINUM, DIAMOND
    }
}