package com.sharemate.gateway.request;

import com.sharemate.gateway.util.Headers;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ItemRequestClient {
    private final RestClient restClient;

    public ItemRequestClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Object create(Long userId, ItemRequestCreateDto dto) {
        return restClient.post().uri("/requests")
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .body(dto)
                .retrieve().body(Object.class);
    }

    public Object getOwn(Long userId) {
        return restClient.get().uri("/requests")
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object getAll(Long userId, int from, int size) {
        return restClient.get().uri("/requests/all?from={from}&size={size}", from, size)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object get(Long userId, Long requestId) {
        return restClient.get().uri("/requests/{id}", requestId)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }
}