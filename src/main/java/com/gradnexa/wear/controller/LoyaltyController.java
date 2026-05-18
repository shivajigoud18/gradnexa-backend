package com.gradnexa.wear.controller;

import com.gradnexa.wear.dto.ApiResponse;
import com.gradnexa.wear.dto.LoyaltyDto;
import com.gradnexa.wear.service.AuthService;
import com.gradnexa.wear.service.LoyaltyService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/loyalty")
@RequiredArgsConstructor
public class LoyaltyController {

    private final LoyaltyService loyaltyService;
    private final AuthService    authService;

    /** Get full loyalty account — points, tier, transactions, referral code */
    @GetMapping
    public ResponseEntity<ApiResponse<LoyaltyDto>> getAccount() {
        return ResponseEntity.ok(ApiResponse.success(
                loyaltyService.getDto(authService.getCurrentUser())));
    }

    /** Preview: how much ₹ discount for N points against an order total */
    @PostMapping("/preview-redeem")
    public ResponseEntity<ApiResponse<Map<String, Object>>> previewRedeem(
            @RequestBody RedeemPreviewRequest req) {
        BigDecimal discount = loyaltyService.calculateRedeemValue(
                authService.getCurrentUser(), req.getPoints(), req.getOrderTotal());
        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "points",   req.getPoints(),
                "discount", discount)));
    }

    @Data
    public static class RedeemPreviewRequest {
        private int points;
        private BigDecimal orderTotal;
    }
}