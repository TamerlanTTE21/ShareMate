package com.sharemate.gateway.booking;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingCreateDto {
    @NotNull(message = "Нужно указать вещь")
    private Long itemId;

    @NotNull(message = "Нужна дата начала")
    @FutureOrPresent(message = "Дата начала не может быть в прошлом")
    private LocalDateTime start;

    @NotNull(message = "Нужна дата окончания")
    @Future(message = "Дата окончания должна быть в будущем")
    private LocalDateTime end;

    @JsonIgnore
    @AssertTrue(message = "Дата окончания должна быть позже даты начала")
    public boolean isPeriodValid() {
        return start == null || end == null || end.isAfter(start);
    }
}