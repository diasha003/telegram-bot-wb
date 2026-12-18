package org.example.telegrambotwb.dto;
import java.util.UUID;

public record SellerReportSubscriptionDto(
        Long chatId,
        UUID sellerId,
        String sellerName,
        String type
) {}

