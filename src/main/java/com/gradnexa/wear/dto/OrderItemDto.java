package com.gradnexa.wear.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderItemDto {
    private Long id;
    private Long productId;
    private String productName;
    private String productImage;
    private String size;
    private String color;
    private int quantity;
    private BigDecimal price;
    private BigDecimal total;

    // ── Custom print fields ──────────────────────────────────────────────────
    private String customImageUrl;       // Customer's uploaded design — admin downloads this
    private String customPlacement;      // FRONT / BACK / LEFT_CHEST
    private String customInstructions;   // Special notes from customer
    private Boolean designDownloaded;    // Admin marks true after downloading for print
}