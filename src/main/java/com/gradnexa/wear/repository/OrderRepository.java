package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.Order;
import com.gradnexa.wear.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // ── Basic finders ─────────────────────────────────────────────────────────
    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    List<Order> findAllByOrderByCreatedAtDesc();

    // ── Revenue queries (used by AdminService) ────────────────────────────────
    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o WHERE o.paymentStatus = 'PAID'")
    BigDecimal getTotalRevenue();

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o " +
            "WHERE o.paymentStatus = 'PAID' AND o.createdAt >= :since")
    BigDecimal getRevenueSince(@Param("since") LocalDateTime since);

    // ── Count helpers ─────────────────────────────────────────────────────────
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :since")
    long countOrdersSince(@Param("since") LocalDateTime since);

    // ── Collaborative filtering (RecommendationService) ───────────────────────
    @Query("SELECT DISTINCT oi2.productId FROM Order o " +
            "JOIN o.items oi1 JOIN o.items oi2 " +
            "WHERE oi1.productId = :productId AND oi2.productId <> :productId")
    List<Long> findProductsCoOrderedWith(@Param("productId") Long productId);
}