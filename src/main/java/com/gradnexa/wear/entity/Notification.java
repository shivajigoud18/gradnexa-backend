package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notification_user", columnList = "user_id"),
        @Index(name = "idx_notification_read",  columnList = "is_read")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
// FIX: Do NOT use @Builder directly when you have @Builder.Default on boolean fields
// with Lombok — it causes "cannot find symbol class Builder".
// Solution: use explicit builder via @Builder on class level but rename boolean fields
// to avoid Lombok's "is" prefix stripping conflict.
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    private String referenceId;
    private String referenceType;

    // FIX: rename from isRead -> read and isAdminNotification -> adminNotification
    // so Lombok @Builder.Default works without the "is" prefix stripping issue.
    // Lombok strips "is" from boolean field names when generating builder methods,
    // causing the builder method to be named "read()" not "isRead()" — which
    // then clashes with @Builder.Default initialization.
    @Column(name = "is_read")
    @Builder.Default
    private boolean read = false;

    @Column(name = "is_admin_notification")
    @Builder.Default
    private boolean adminNotification = false;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // Keep convenience methods for backward compatibility with existing code
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public boolean isAdminNotification() { return adminNotification; }
    public void setAdminNotification(boolean adminNotification) { this.adminNotification = adminNotification; }

    public enum NotificationType {
        ORDER_PLACED,
        ORDER_CONFIRMED,
        ORDER_PROCESSING,
        ORDER_SHIPPED,
        ORDER_OUT_FOR_DELIVERY,
        ORDER_DELIVERED,
        ORDER_CANCELLED,
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        NEW_ORDER_ADMIN,
        ABANDONED_CART
    }
}