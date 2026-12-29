package com.sharemate.gateway.booking;

import com.sharemate.gateway.util.Headers;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BookingClient {
    private final RestClient restClient;

    public BookingClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Object create(Long userId, BookingCreateDto dto) {
        return restClient.post().uri("/bookings")
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .body(dto)
                .retrieve().body(Object.class);
    }

    public Object approve(Long userId, Long bookingId, boolean approved) {
        return restClient.patch()
                .uri("/bookings/{id}?approved={approved}", bookingId, approved)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object get(Long userId, Long bookingId) {
        return restClient.get().uri("/bookings/{id}", bookingId)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object getByBooker(Long userId, BookingState state, int from, int size) {
        return restClient.get()
                .uri("/bookings?state={state}&from={from}&size={size}", state, from, size)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object getByOwner(Long userId, BookingState state, int from, int size) {
        return restClient.get()
                .uri("/bookings/owner?state={state}&from={from}&size={size}", state, from, size)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }}