package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    // FIX: field renamed from isAdminNotification -> adminNotification
    List<Notification> findByAdminNotificationTrueOrderByCreatedAtDesc();

    // FIX: field renamed from isRead -> read
    long countByUserIdAndReadFalse(Long userId);

    long countByAdminNotificationTrueAndReadFalse();

    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.user.id = :userId")
    void markAllReadForUser(@Param("userId") Long userId);

    @Transactional
    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.adminNotification = true")
    void markAllAdminRead();
}