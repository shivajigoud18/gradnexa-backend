package com.gradnexa.wear.controller;

import com.gradnexa.wear.dto.ApiResponse;
import com.gradnexa.wear.dto.ProductDto;
import com.gradnexa.wear.service.AuthService;
import com.gradnexa.wear.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final AuthService           authService;

    /** Personalized — requires auth */
    @GetMapping("/for-you")
    public ResponseEntity<ApiResponse<List<ProductDto>>> forYou(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                recommendationService.getPersonalized(authService.getCurrentUser(), limit)));
    }

    /** Customers also bought — public */
    @GetMapping("/also-bought/{productId}")
    public ResponseEntity<ApiResponse<List<ProductDto>>> alsoBought(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                recommendationService.getAlsoBought(productId, limit)));
    }

    /** Related products — public */
    @GetMapping("/related/{productId}")
    public ResponseEntity<ApiResponse<List<ProductDto>>> related(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                recommendationService.getRelated(productId, limit)));
    }

    /** Trending — public */
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<List<ProductDto>>> trending(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                recommendationService.getTrending(limit)));
    }
}