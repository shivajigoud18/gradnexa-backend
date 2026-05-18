package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "referral_codes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReferralCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User owner;

    @Column(unique = true, nullable = false)
    private String code;  // e.g. "ARYAN-GN42"

    @Builder.Default
    private int totalReferrals = 0;

    @Builder.Default
    private int successfulReferrals = 0;  // placed at least 1 order

    @CreationTimestamp
    private LocalDateTime createdAt;
}