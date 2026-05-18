package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserId(Long userId);

    // Standard items (no custom design) — used for merging duplicates
    Optional<CartItem> findByUserIdAndProductIdAndSizeAndColorAndCustomImageUrlIsNull(
            Long userId, Long productId, String size, String color);

    // Legacy finder kept for compatibility
    Optional<CartItem> findByUserIdAndProductIdAndSizeAndColor(
            Long userId, Long productId, String size, String color);

    @Transactional
    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);

    // AbandonedCartService
    @Query("SELECT DISTINCT c.user.id FROM CartItem c " +
            "WHERE c.user.id NOT IN (" +
            "  SELECT o.user.id FROM com.gradnexa.wear.entity.Order o " +
            "  WHERE o.createdAt >= :cutoff" +
            ")")
    List<Long> findUserIdsWithAbandonedCarts(@Param("cutoff") LocalDateTime cutoff);
}