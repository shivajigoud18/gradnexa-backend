package com.gradnexa.wear.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
public class LoyaltyDto {
    private int    currentPoints;
    private int    lifetimePoints;
    private String tier;
    private String tierBenefits;
    private String nextTier;
    private int    pointsToNextTier;
    private String referralCode;
    private double redeemableRupees;
    private List<TxDto> transactions;

    @Data @Builder
    public static class TxDto {
        private String type;
        private int    points;
        private String description;
        private LocalDateTime createdAt;
    }
}