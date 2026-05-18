package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    private DiscountType discountType;

    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;

    private LocalDateTime validFrom;
    private LocalDateTime validUntil;

    private int usageLimit;

    // FIX: @Builder.Default — without it builder().build() sets usedCount = 0
    //      (same as default for int, but Lombok still warns about the ignored
    //       initializer and it makes the intent explicit)
    @Builder.Default
    private int usedCount = 0;

    // FIX: @Builder.Default — without it builder().build() sets active = false,
    //      making every newly created coupon immediately inactive
    @Builder.Default
    private boolean active = true;

    public enum DiscountType {
        PERCENTAGE,
        FIXED
    }
}