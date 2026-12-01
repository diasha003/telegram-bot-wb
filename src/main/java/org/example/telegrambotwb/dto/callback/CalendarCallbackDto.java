package org.example.telegrambotwb.dto.callback;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.codec.binary.Base64;

import java.io.Serializable;
import java.nio.ByteBuffer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CalendarCallbackDto implements Serializable {

    @JsonProperty("y")
    private Integer year;

    @JsonProperty("m")
    private Integer month;

    @JsonProperty("s")
    private Integer showWeekList;


    public String toBase64() {
        ByteBuffer buffer = ByteBuffer.allocate(3*Integer.BYTES);

        buffer.putInt(year);
        buffer.putInt(month);
        buffer.putInt(showWeekList);

        return new String(Base64.encodeBase64(buffer.array()));
    }

    public static CalendarCallbackDto fromBase64(String base64) {
        byte[] bytes = Base64.decodeBase64(base64);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        List<Integer> numbers = new ArrayList<>();
        while (buffer.remaining() >= Integer.BYTES) {
            numbers.add(buffer.getInt());
        }

        int year = numbers.get(0);
        int month = numbers.get(1);
        int showWeekList = numbers.get(2);

        return new CalendarCallbackDto(year, month, showWeekList);
    }

}
