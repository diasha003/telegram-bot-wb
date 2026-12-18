package org.example.telegrambotwb.dto;

import java.util.UUID;

public record ChatSellerDto (
        Long chatId,
        UUID sellerId,
        String sellerName
){
}
