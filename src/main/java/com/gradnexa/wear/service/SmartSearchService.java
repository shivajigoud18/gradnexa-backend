package com.gradnexa.wear.service;

import com.gradnexa.wear.entity.Product;
import com.gradnexa.wear.repository.ProductRepository;
import com.gradnexa.wear.repository.SearchLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class SmartSearchService {

    private final ProductRepository   productRepo;
    private final SearchLogRepository searchLogRepo;

    public List<String> getSuggestions(String query) {
        if (query == null || query.trim().length() < 2) return List.of();
        String q = query.trim().toLowerCase();

        // 1. Prefix matches from product names
        List<String> productNames = productRepo
                .findTop8ByNameContainingIgnoreCaseAndActiveTrue(q)
                .stream()
                .map(Product::getName)
                .collect(Collectors.toList());

        // 2. Typo correction fallback
        if (productNames.isEmpty()) {
            productNames = productRepo.findTop20ByActiveTrue().stream()
                    .filter(p -> levenshtein(p.getName().toLowerCase(), q) <= 3)
                    .sorted(Comparator.comparingInt(p -> levenshtein(p.getName().toLowerCase(), q)))
                    .limit(5)
                    .map(Product::getName)
                    .collect(Collectors.toList());
        }

        // 3. Category shortcuts
        List<String> cats = Stream.of(
                        "anime", "coding", "hoodies", "streetwear", "oversized", "motivational")
                .filter(c -> c.startsWith(q) || q.startsWith(c))
                .map(c -> Character.toUpperCase(c.charAt(0)) + c.substring(1) + " collection")
                .collect(Collectors.toList());

        return Stream.concat(cats.stream(), productNames.stream())
                .distinct().limit(8).collect(Collectors.toList());
    }

    @Cacheable(value = "trending-searches", unless = "#result.isEmpty()")
    public List<String> getTrending() {
        List<String> fromLogs = searchLogRepo.findTopSearches(10);
        if (!fromLogs.isEmpty()) return fromLogs;
        return List.of("Naruto tee", "hoodie", "anime", "coding",
                "streetwear", "oversized", "Attack on Titan", "dev merch");
    }

    public void logSearch(String query) {
        if (query == null || query.trim().isBlank()) return;
        searchLogRepo.incrementOrInsert(query.trim().toLowerCase());
    }

    private int levenshtein(String a, String b) {
        int[] dp = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) dp[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int prev = i;
            for (int j = 1; j <= b.length(); j++) {
                int temp = dp[j];
                dp[j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? dp[j - 1]
                        : 1 + Math.min(dp[j - 1], Math.min(dp[j], prev));
                prev = temp;
            }
        }
        return dp[b.length()];
    }
}