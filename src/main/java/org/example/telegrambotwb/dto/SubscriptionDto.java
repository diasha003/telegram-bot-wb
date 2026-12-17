package org.example.telegrambotwb.dto;
import java.util.UUID;

public record SubscriptionDto (
        Long chatId,
        UUID sellerId,
        String sellerName,
        String type
) {}

