package org.example.telegrambotwb.dto.callback.subscription;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.codec.binary.Base64;
import org.example.telegrambotwb.dto.callback.calendar.CalendarDateCallbackDto;

import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Data
public class SubscriptionCallbackDto
{
    public Long chatId;

    public UUID sellerId;


    public String toBase64() {
        ByteBuffer buffer = ByteBuffer.allocate(Long.BYTES*3);

        buffer.putLong(chatId);
        buffer.putLong(sellerId.getMostSignificantBits());
        buffer.putLong(sellerId.getLeastSignificantBits());

        return new String(Base64.encodeBase64(buffer.array()));
    }

    public static SubscriptionCallbackDto fromBase64(String base64) {
        byte[] bytes = Base64.decodeBase64(base64);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        Long decodeChatId = buffer.getLong();
        UUID decodeSellerId = new UUID(buffer.getLong(), buffer.getLong());

        return new SubscriptionCallbackDto(decodeChatId, decodeSellerId);
    }

}
