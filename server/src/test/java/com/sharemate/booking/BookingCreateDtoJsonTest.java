package com.sharemate.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.boot.test.json.JsonContent;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class BookingCreateDtoJsonTest {

    @Autowired
    private JacksonTester<BookingCreateDto> json;

    @Test
    void serialize_writesDatesInIsoFormat() throws Exception {
        BookingCreateDto dto = new BookingCreateDto();
        dto.setItemId(3L);
        dto.setStart(LocalDateTime.of(2026, 12, 30, 10, 0));
        dto.setEnd(LocalDateTime.of(2026, 12, 31, 10, 0));

        JsonContent<BookingCreateDto> result = json.write(dto);

        assertThat(result).extractingJsonPathNumberValue("$.itemId").isEqualTo(3);
        assertThat(result).extractingJsonPathStringValue("$.start").isEqualTo("2026-12-30T10:00:00");
        assertThat(result).extractingJsonPathStringValue("$.end").isEqualTo("2026-12-31T10:00:00");
    }

    @Test
    void deserialize_readsDatesFromIsoFormat() throws Exception {
        String content = """
                {"itemId": 3, "start": "2026-12-30T10:00:00", "end": "2026-12-31T10:00:00"}
                """;

        BookingCreateDto dto = json.parseObject(content);

        assertThat(dto.getItemId()).isEqualTo(3L);
        assertThat(dto.getStart()).isEqualTo(LocalDateTime.of(2026, 12, 30, 10, 0));
        assertThat(dto.getEnd()).isEqualTo(LocalDateTime.of(2026, 12, 31, 10, 0));
    }
}
