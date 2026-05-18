package com.gradnexa.wear.dto;

import com.gradnexa.wear.entity.Notification.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationDto {
    private Long             id;
    private NotificationType type;
    private String           title;
    private String           message;
    private String           referenceId;
    private String           referenceType;
    private boolean          isRead;
    private boolean          isAdminNotification;
    private LocalDateTime    createdAt;
}