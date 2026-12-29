package com.sharemate.gateway.item;

import com.sharemate.gateway.util.Headers;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ItemClient {
    private final RestClient restClient;

    public ItemClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Object create(Long userId, ItemCreateDto dto) {
        return restClient.post().uri("/items")
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .body(dto)
                .retrieve().body(Object.class);
    }

    public Object update(Long userId, Long itemId, ItemUpdateDto dto) {
        return restClient.patch().uri("/items/{id}", itemId)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .body(dto)
                .retrieve().body(Object.class);
    }

    public Object get(Long userId, Long itemId) {
        return restClient.get().uri("/items/{id}", itemId)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object getAll(Long userId, int from, int size) {
        return restClient.get().uri("/items?from={from}&size={size}", from, size)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .retrieve().body(Object.class);
    }

    public Object search(String text, int from, int size) {
        return restClient.get()
                .uri("/items/search?text={text}&from={from}&size={size}", text, from, size)
                .retrieve().body(Object.class);
    }

    public Object addComment(Long userId, Long itemId, CommentCreateDto dto) {
        return restClient.post().uri("/items/{id}/comment", itemId)
                .header(Headers.HEADER_ID, String.valueOf(userId))
                .body(dto)
                .retrieve().body(Object.class);
    }
}