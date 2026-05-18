package com.gradnexa.wear.service;

import com.gradnexa.wear.dto.NotificationDto;
import com.gradnexa.wear.entity.Notification;
import com.gradnexa.wear.entity.Notification.NotificationType;
import com.gradnexa.wear.entity.Order;
import com.gradnexa.wear.entity.User;
import com.gradnexa.wear.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void notifyOrderPlaced(Order order) {
        save(Notification.builder()
                .user(order.getUser())
                .type(NotificationType.ORDER_PLACED)
                .title("Order Placed! 🎉")
                .message("Your order #" + order.getOrderNumber()
                        + " has been placed successfully. Total: ₹" + order.getTotal())
                .referenceId(order.getOrderNumber())
                .referenceType("ORDER")
                .build());

        // Admin notification — FIX: use adminNotification() not isAdminNotification()
        save(Notification.builder()
                .type(NotificationType.NEW_ORDER_ADMIN)
                .title("New Order Received 🛒")
                .message("Order #" + order.getOrderNumber() + " placed by "
                        + order.getUser().getFirstName() + " " + order.getUser().getLastName()
                        + " — ₹" + order.getTotal())
                .referenceId(order.getOrderNumber())
                .referenceType("ORDER")
                .adminNotification(true)
                .build());
    }

    public void notifyPaymentSuccess(Order order) {
        save(Notification.builder()
                .user(order.getUser())
                .type(NotificationType.PAYMENT_SUCCESS)
                .title("Payment Confirmed ✅")
                .message("Payment of ₹" + order.getTotal()
                        + " for order #" + order.getOrderNumber() + " was successful.")
                .referenceId(order.getOrderNumber())
                .referenceType("ORDER")
                .build());
    }

    public void notifyStatusChanged(Order order) {
        Notification.NotificationBuilder builder = Notification.builder()
                .user(order.getUser())
                .referenceId(order.getOrderNumber())
                .referenceType("ORDER");

        switch (order.getStatus()) {
            case CONFIRMED:
                save(builder.type(NotificationType.ORDER_CONFIRMED)
                        .title("Order Confirmed 👍")
                        .message("Your order #" + order.getOrderNumber()
                                + " has been confirmed and is being prepared.")
                        .build());
                break;
            case PROCESSING:
                save(builder.type(NotificationType.ORDER_PROCESSING)
                        .title("Order Being Prepared ⚙️")
                        .message("We're printing and preparing your order #"
                                + order.getOrderNumber() + ". Hang tight!")
                        .build());
                break;
            case SHIPPED:
                save(builder.type(NotificationType.ORDER_SHIPPED)
                        .title("Order Shipped! 🚚")
                        .message("Your order #" + order.getOrderNumber() + " is on its way!"
                                + (order.getTrackingNumber() != null
                                ? " Tracking: " + order.getTrackingNumber() : ""))
                        .build());
                break;
            case DELIVERED:
                save(builder.type(NotificationType.ORDER_DELIVERED)
                        .title("Order Delivered! 📦")
                        .message("Your order #" + order.getOrderNumber()
                                + " has been delivered. Enjoy your GradNexa wear!")
                        .build());
                break;
            case CANCELLED:
                save(builder.type(NotificationType.ORDER_CANCELLED)
                        .title("Order Cancelled ❌")
                        .message("Your order #" + order.getOrderNumber()
                                + " has been cancelled. Refund in 5–7 days.")
                        .build());
                break;
            default:
                break;
        }
    }

    public void sendAbandonedCartNotification(User user) {
        save(Notification.builder()
                .user(user)
                .type(NotificationType.ABANDONED_CART)
                .title("You left something behind! 🛒")
                .message("Hey " + user.getFirstName()
                        + ", you have items in your cart. Complete your order before they sell out!")
                .referenceType("CART")
                .build());
    }

    public List<NotificationDto> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<NotificationDto> getAdminNotifications() {
        return notificationRepository.findByAdminNotificationTrueOrderByCreatedAtDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    public long getAdminUnreadCount() {
        return notificationRepository.countByAdminNotificationTrueAndReadFalse();
    }

    @Transactional
    public void markRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllReadForUser(Long userId) {
        notificationRepository.markAllReadForUser(userId);
    }

    @Transactional
    public void markAllAdminRead() {
        notificationRepository.markAllAdminRead();
    }

    private void save(Notification n) {
        notificationRepository.save(n);
    }

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .isRead(n.isRead())
                .isAdminNotification(n.isAdminNotification())
                .createdAt(n.getCreatedAt())
                .build();
    }
}