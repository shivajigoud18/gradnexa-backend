package com.gradnexa.wear.service;

import com.gradnexa.wear.entity.User;
import com.gradnexa.wear.repository.CartItemRepository;
import com.gradnexa.wear.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Runs every hour. Finds users whose cart has items but no order placed
 * in the last 1 hour. Fires a notification + (optionally email) reminder.
 *
 * EXTEND: plug in JavaMailSender or Resend.com for actual email delivery.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AbandonedCartService {

    private final CartItemRepository   cartItemRepo;
    private final UserRepository       userRepo;
    private final NotificationService  notificationService;

    // Runs every hour
    @Scheduled(fixedRate = 3_600_000)
    public void recoverAbandonedCarts() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(1);

        // Find users who have cart items older than 1 hour but haven't placed an order
        List<Long> userIds = cartItemRepo.findUserIdsWithAbandonedCarts(cutoff);

        for (Long userId : userIds) {
            userRepo.findById(userId).ifPresent(user -> {
                log.info("Abandoned cart recovery triggered for user: {}", user.getEmail());
                sendAbandonedCartNotification(user);
            });
        }
    }

    private void sendAbandonedCartNotification(User user) {
        // In-app notification
        notificationService.sendAbandonedCartNotification(user);

        // TODO: send email via JavaMailSender / Resend
        // emailService.sendAbandonedCartEmail(user);
    }
}