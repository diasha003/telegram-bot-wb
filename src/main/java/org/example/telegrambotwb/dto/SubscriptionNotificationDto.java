package org.example.telegrambotwb.dto;

import org.example.telegrambotwb.entity.ReportType;
import java.util.UUID;

public record SubscriptionNotificationDto(
        Long chatId,
        ReportType reportType,
        UUID sellerId,
        UUID reportId
) {
}


