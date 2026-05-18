package com.gradnexa.wear.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartRequest {

    @NotNull
    private Long productId;

    private String size;
    private String color;

    // FIX: @Builder ignores `= 1` without @Builder.Default.
    //      Without this, builder().build() gives quantity = 0 instead of 1.
    @Min(1)
    @Builder.Default
    private int quantity = 1;

    // Custom print fields
    private String customImageUrl;
    private String customPlacement;
    private String customInstructions;
}