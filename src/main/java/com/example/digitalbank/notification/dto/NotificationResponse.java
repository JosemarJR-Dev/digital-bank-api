package com.example.digitalbank.notification.dto;

import com.example.digitalbank.notification.entity.NotificationStatus;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long accountId,
        Long transferId,
        String message,
        NotificationStatus status,
        LocalDateTime createdAt
) {
}
