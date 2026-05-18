package com.gradnexa.wear.service;

import com.gradnexa.wear.dto.ProductDto;
import com.gradnexa.wear.entity.Product;
import com.gradnexa.wear.entity.User;
import com.gradnexa.wear.repository.OrderRepository;
import com.gradnexa.wear.repository.ProductRepository;
import com.gradnexa.wear.repository.WishlistItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OrderRepository       orderRepo;
    private final ProductRepository     productRepo;
    private final WishlistItemRepository wishlistRepo;
    private final ProductService        productService;

    // ── "Recommended For You" — based on user's order history + wishlist ─────
    public List<ProductDto> getPersonalized(User user, int limit) {
        // 1. Gather categories the user has bought / wishlisted
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> boughtProductIds = new HashSet<>();

        orderRepo.findByUserIdOrderByCreatedAtDesc(user.getId())
                .forEach(order -> order.getItems().forEach(item -> {
                    boughtProductIds.add(item.getProductId());
                    productRepo.findById(item.getProductId())
                            .ifPresent(p -> { if (p.getCategory() != null) categoryIds.add(p.getCategory().getId()); });
                }));

        wishlistRepo.findByUserId(user.getId())
                .forEach(w -> { if (w.getProduct().getCategory() != null)
                    categoryIds.add(w.getProduct().getCategory().getId()); });

        // 2. Find products in those categories, exclude already bought
        List<Product> candidates = categoryIds.isEmpty()
                ? productRepo.findTop20ByActiveTrueOrderBySoldCountDesc()
                : productRepo.findByCategoryIdInAndActiveTrueOrderBySoldCountDesc(categoryIds);

        return candidates.stream()
                .filter(p -> !boughtProductIds.contains(p.getId()))
                .limit(limit)
                .map(productService::toDto)
                .collect(Collectors.toList());
    }

    // ── "Customers Also Bought" — collaborative filtering ───────────────────
    @Cacheable(value = "also-bought", key = "#productId")
    public List<ProductDto> getAlsoBought(Long productId, int limit) {
        // Find all orders containing this product
        List<Long> coOrderedProductIds = orderRepo.findProductsCoOrderedWith(productId);

        if (coOrderedProductIds.isEmpty()) {
            // Fall back: same category trending
            return productRepo.findById(productId)
                    .filter(p -> p.getCategory() != null)
                    .map(p -> productRepo
                            .findTop8ByCategoryIdAndActiveTrueAndIdNotOrderBySoldCountDesc(
                                    p.getCategory().getId(), productId)
                            .stream().limit(limit).map(productService::toDto).collect(Collectors.toList()))
                    .orElse(List.of());
        }

        return productRepo.findAllById(coOrderedProductIds).stream()
                .filter(p -> !p.getId().equals(productId))
                .limit(limit)
                .map(productService::toDto)
                .collect(Collectors.toList());
    }

    // ── "Related Products" — same category, similar price range ─────────────
    @Cacheable(value = "related-products", key = "#productId")
    public List<ProductDto> getRelated(Long productId, int limit) {
        return productRepo.findById(productId).map(p -> {
            var priceMin = p.getPrice().multiply(java.math.BigDecimal.valueOf(0.7));
            var priceMax = p.getPrice().multiply(java.math.BigDecimal.valueOf(1.3));
            return productRepo
                    .findRelated(p.getCategory() != null ? p.getCategory().getId() : null,
                            productId, priceMin, priceMax, limit)
                    .stream().map(productService::toDto).collect(Collectors.toList());
        }).orElse(List.of());
    }

    // ── "Trending Now" — highest sold this week ──────────────────────────────
    @Cacheable(value = "trending-products")
    public List<ProductDto> getTrending(int limit) {
        return productRepo.findTop20ByActiveTrueOrderBySoldCountDesc()
                .stream().limit(limit).map(productService::toDto).collect(Collectors.toList());
    }
}