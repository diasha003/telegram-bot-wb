package org.example.telegrambotwb.dto;

import lombok.Data;
import java.util.UUID;

@Data
public class SubscriptionDto {

    public Long chatId;
    public UUID sellerId;
    public String sellerName;
    public String type;

}
