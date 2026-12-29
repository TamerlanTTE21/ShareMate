package com.sharemate.gateway.booking;

import com.sharemate.gateway.util.Headers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {
    private final BookingClient bookingClient;

    public BookingController(BookingClient bookingClient) {
        this.bookingClient = bookingClient;
    }

    @PostMapping
    public Object create(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @Valid @RequestBody BookingCreateDto dto) {
        return bookingClient.create(userId, dto);
    }

    @PatchMapping("/{bookingId}")
    public Object approve(@RequestHeader(Headers.HEADER_ID) Long userId,
                                          @PathVariable Long bookingId,
                                          @RequestParam boolean approved) {
        return bookingClient.approve(userId, bookingId, approved);
    }

    @GetMapping("/{bookingId}")
    public Object get(@RequestHeader(Headers.HEADER_ID) Long userId,
                                      @PathVariable Long bookingId) {
        return bookingClient.get(userId, bookingId);
    }

    @GetMapping
    public Object getByBooker(@RequestHeader(Headers.HEADER_ID) Long userId,
                                              @RequestParam(defaultValue = "ALL") BookingState state,
                                              @Min(0) @RequestParam(defaultValue = "0") int from,
                                              @Min(1) @RequestParam(defaultValue = "10") int size) {
        return bookingClient.getByBooker(userId, state, from, size);
    }

    @GetMapping("/owner")
    public Object getByOwner(@RequestHeader(Headers.HEADER_ID) Long userId,
                                             @RequestParam(defaultValue = "ALL") BookingState state,
                                             @Min(0) @RequestParam(defaultValue = "0") int from,
                                             @Min(1) @RequestParam(defaultValue = "10") int size) {
        return bookingClient.getByOwner(userId, state, from, size);
    }
}