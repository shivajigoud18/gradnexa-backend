package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    // ── Existing ──────────────────────────────────────────────────────────────
    List<Product> findByFeaturedTrueAndActiveTrue();
    List<Product> findByTrendingTrueAndActiveTrue();
    List<Product> findByCategoryIdAndActiveTrue(Long categoryId);
    List<Product> findByCategorySlugAndActiveTrue(String slug);

    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<Product> searchProducts(@Param("query") String query);

    @Query("SELECT p FROM Product p WHERE p.active = true ORDER BY p.soldCount DESC")
    List<Product> findTopSelling();

    // ── SmartSearchService ────────────────────────────────────────────────────
    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) ORDER BY p.name")
    List<Product> findTop8ByNameContainingIgnoreCaseAndActiveTrue(@Param("query") String query,
                                                                  org.springframework.data.domain.Pageable pageable);

    default List<Product> findTop8ByNameContainingIgnoreCaseAndActiveTrue(String query) {
        return findTop8ByNameContainingIgnoreCaseAndActiveTrue(query,
                org.springframework.data.domain.PageRequest.of(0, 8));
    }

    @Query("SELECT p FROM Product p WHERE p.active = true")
    List<Product> findTop20ByActiveTrue(org.springframework.data.domain.Pageable pageable);

    default List<Product> findTop20ByActiveTrue() {
        return findTop20ByActiveTrue(org.springframework.data.domain.PageRequest.of(0, 20));
    }

    // ── RecommendationService ─────────────────────────────────────────────────
    @Query("SELECT p FROM Product p WHERE p.active = true ORDER BY p.soldCount DESC")
    List<Product> findTop20ByActiveTrueOrderBySoldCountDesc(
            org.springframework.data.domain.Pageable pageable);

    default List<Product> findTop20ByActiveTrueOrderBySoldCountDesc() {
        return findTop20ByActiveTrueOrderBySoldCountDesc(
                org.springframework.data.domain.PageRequest.of(0, 20));
    }

    @Query("SELECT p FROM Product p WHERE p.category.id IN :categoryIds " +
            "AND p.active = true ORDER BY p.soldCount DESC")
    List<Product> findByCategoryIdInAndActiveTrueOrderBySoldCountDesc(
            @Param("categoryIds") Set<Long> categoryIds);

    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId " +
            "AND p.active = true AND p.id <> :excludeId ORDER BY p.soldCount DESC")
    List<Product> findTop8ByCategoryIdAndActiveTrueAndIdNotOrderBySoldCountDesc(
            @Param("categoryId") Long categoryId,
            @Param("excludeId") Long excludeId,
            org.springframework.data.domain.Pageable pageable);

    default List<Product> findTop8ByCategoryIdAndActiveTrueAndIdNotOrderBySoldCountDesc(
            Long categoryId, Long excludeId) {
        return findTop8ByCategoryIdAndActiveTrueAndIdNotOrderBySoldCountDesc(
                categoryId, excludeId,
                org.springframework.data.domain.PageRequest.of(0, 8));
    }

    @Query("SELECT p FROM Product p WHERE p.active = true " +
            "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
            "AND p.id <> :excludeId " +
            "AND p.price BETWEEN :minPrice AND :maxPrice " +
            "ORDER BY p.soldCount DESC")
    List<Product> findRelated(@Param("categoryId") Long categoryId,
                              @Param("excludeId")  Long excludeId,
                              @Param("minPrice")   BigDecimal minPrice,
                              @Param("maxPrice")   BigDecimal maxPrice,
                              org.springframework.data.domain.Pageable pageable);

    default List<Product> findRelated(Long categoryId, Long excludeId,
                                      BigDecimal minPrice, BigDecimal maxPrice, int limit) {
        return findRelated(categoryId, excludeId, minPrice, maxPrice,
                org.springframework.data.domain.PageRequest.of(0, limit));
    }
}