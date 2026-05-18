package com.gradnexa.wear.service;

import com.gradnexa.wear.dto.LoyaltyDto;
import com.gradnexa.wear.entity.*;
import com.gradnexa.wear.entity.LoyaltyAccount.LoyaltyTier;
import com.gradnexa.wear.entity.LoyaltyTransaction.TransactionType;
import com.gradnexa.wear.exception.BadRequestException;
import com.gradnexa.wear.repository.LoyaltyAccountRepository;
import com.gradnexa.wear.repository.ReferralCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoyaltyService {

    private final LoyaltyAccountRepository loyaltyRepo;
    private final ReferralCodeRepository   referralRepo;

    // ── Points earning rates ──────────────────────────────────────────────────
    private static final int POINTS_PER_100_RS   = 10;   // ₹100 spent = 10 pts
    private static final int POINTS_REVIEW        = 50;
    private static final int POINTS_SIGNUP        = 100;
    private static final int POINTS_REFERRAL_OWNER= 200;
    private static final int POINTS_PER_RUPEE_REDEEM = 1; // 100 pts = ₹10 (1 pt = ₹0.10)
    private static final int MIN_REDEEM_POINTS    = 100;
    private static final int MAX_REDEEM_PCT       = 20;   // can redeem max 20% of order value

    // ── Account bootstrap ────────────────────────────────────────────────────

    @Transactional
    public LoyaltyAccount getOrCreate(User user) {
        return loyaltyRepo.findByUserId(user.getId()).orElseGet(() -> {
            LoyaltyAccount acc = LoyaltyAccount.builder().user(user).build();
            acc = loyaltyRepo.save(acc);
            addPoints(acc, POINTS_SIGNUP, TransactionType.EARNED_SIGNUP, "Welcome bonus!", null);
            return acc;
        });
    }

    // ── Earning ──────────────────────────────────────────────────────────────

    @Transactional
    public void earnOnPurchase(User user, BigDecimal orderTotal, String orderNumber) {
        LoyaltyAccount acc = getOrCreate(user);
        int pts = (int) (orderTotal.doubleValue() / 100) * POINTS_PER_100_RS;
        if (pts > 0) addPoints(acc, pts, TransactionType.EARNED_PURCHASE,
                "Earned for order " + orderNumber, orderNumber);
    }

    @Transactional
    public void earnOnReview(User user, Long productId) {
        LoyaltyAccount acc = getOrCreate(user);
        addPoints(acc, POINTS_REVIEW, TransactionType.EARNED_REVIEW,
                "Review bonus for product #" + productId, null);
    }

    // ── Referral ─────────────────────────────────────────────────────────────

    public String getOrCreateReferralCode(User user) {
        return referralRepo.findByOwnerId(user.getId())
                .map(ReferralCode::getCode)
                .orElseGet(() -> {
                    String code = user.getFirstName().toUpperCase() + "-GN"
                            + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
                    referralRepo.save(ReferralCode.builder().owner(user).code(code).build());
                    return code;
                });
    }

    @Transactional
    public void processReferralSuccess(String referralCode, User newUser) {
        referralRepo.findByCode(referralCode.toUpperCase()).ifPresent(ref -> {
            ref.setSuccessfulReferrals(ref.getSuccessfulReferrals() + 1);
            referralRepo.save(ref);
            LoyaltyAccount ownerAcc = getOrCreate(ref.getOwner());
            addPoints(ownerAcc, POINTS_REFERRAL_OWNER, TransactionType.EARNED_REFERRAL,
                    "Referral bonus — " + newUser.getFirstName() + " placed first order", null);
        });
    }

    // ── Redemption ───────────────────────────────────────────────────────────

    /**
     * Returns how much rupee discount the user gets for redeeming points.
     * Does NOT deduct points yet — call confirmRedeem at checkout.
     */
    public BigDecimal calculateRedeemValue(User user, int pointsToRedeem, BigDecimal orderTotal) {
        LoyaltyAccount acc = getOrCreate(user);
        if (pointsToRedeem < MIN_REDEEM_POINTS)
            throw new BadRequestException("Minimum " + MIN_REDEEM_POINTS + " points required to redeem");
        if (pointsToRedeem > acc.getCurrentPoints())
            throw new BadRequestException("Insufficient points");
        BigDecimal discount = BigDecimal.valueOf(pointsToRedeem / 10.0); // 100 pts = ₹10
        BigDecimal maxDiscount = orderTotal.multiply(BigDecimal.valueOf(MAX_REDEEM_PCT / 100.0));
        return discount.min(maxDiscount);
    }

    @Transactional
    public void confirmRedeem(User user, int pointsToRedeem, String orderNumber) {
        LoyaltyAccount acc = getOrCreate(user);
        if (pointsToRedeem > acc.getCurrentPoints())
            throw new BadRequestException("Insufficient points");
        acc.setCurrentPoints(acc.getCurrentPoints() - pointsToRedeem);
        LoyaltyTransaction tx = LoyaltyTransaction.builder()
                .account(acc).type(TransactionType.REDEEMED)
                .points(-pointsToRedeem)
                .description("Redeemed on order " + orderNumber)
                .referenceId(orderNumber)
                .build();
        acc.getTransactions().add(tx);
        loyaltyRepo.save(acc);
    }

    // ── DTO ──────────────────────────────────────────────────────────────────

    public LoyaltyDto getDto(User user) {
        LoyaltyAccount acc = getOrCreate(user);
        return LoyaltyDto.builder()
                .currentPoints(acc.getCurrentPoints())
                .lifetimePoints(acc.getLifetimePoints())
                .tier(acc.getTier().name())
                .tierBenefits(tierBenefits(acc.getTier()))
                .nextTier(nextTier(acc.getTier()))
                .pointsToNextTier(pointsToNext(acc))
                .referralCode(getOrCreateReferralCode(user))
                .redeemableRupees(acc.getCurrentPoints() / 10.0)
                .transactions(acc.getTransactions().stream()
                        .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                        .limit(20)
                        .map(t -> LoyaltyDto.TxDto.builder()
                                .type(t.getType().name()).points(t.getPoints())
                                .description(t.getDescription()).createdAt(t.getCreatedAt()).build())
                        .collect(Collectors.toList()))
                .build();
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void addPoints(LoyaltyAccount acc, int pts, TransactionType type, String desc, String ref) {
        acc.setCurrentPoints(acc.getCurrentPoints() + pts);
        acc.setLifetimePoints(acc.getLifetimePoints() + pts);
        acc.recalculateTier();
        LoyaltyTransaction tx = LoyaltyTransaction.builder()
                .account(acc).type(type).points(pts).description(desc).referenceId(ref).build();
        acc.getTransactions().add(tx);
        loyaltyRepo.save(acc);
    }

    private String tierBenefits(LoyaltyTier tier) {
        return switch (tier) {
            case BRONZE   -> "10 pts per ₹100 spent";
            case SILVER   -> "12 pts per ₹100 + free shipping on ₹799+";
            case GOLD     -> "15 pts per ₹100 + priority support";
            case PLATINUM -> "20 pts per ₹100 + early access to drops";
            case DIAMOND  -> "25 pts per ₹100 + exclusive drops + VIP support";
        };
    }

    private String nextTier(LoyaltyTier tier) {
        return switch (tier) {
            case BRONZE   -> "SILVER";
            case SILVER   -> "GOLD";
            case GOLD     -> "PLATINUM";
            case PLATINUM -> "DIAMOND";
            case DIAMOND  -> null;
        };
    }

    private int pointsToNext(LoyaltyAccount acc) {
        return switch (acc.getTier()) {
            case BRONZE   -> 500  - acc.getLifetimePoints();
            case SILVER   -> 2000 - acc.getLifetimePoints();
            case GOLD     -> 5000 - acc.getLifetimePoints();
            case PLATINUM -> 10000- acc.getLifetimePoints();
            case DIAMOND  -> 0;
        };
    }
}