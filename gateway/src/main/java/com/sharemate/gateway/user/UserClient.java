package com.sharemate.gateway.user;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {
    private final RestClient restClient;

    public UserClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public Object create(UserCreateDto dto) {
        return restClient.post().uri("/users").body(dto).retrieve().body(Object.class);
    }

    public Object update(Long userId, UserUpdateDto dto) {
        return restClient.patch().uri("/users/{id}", userId).body(dto).retrieve().body(Object.class);
    }

    public Object get(Long userId) {
        return restClient.get().uri("/users/{id}", userId).retrieve().body(Object.class);
    }

    public Object getAll() {
        return restClient.get().uri("/users").retrieve().body(Object.class);
    }

    public void delete(Long userId) {
        restClient.delete().uri("/users/{id}", userId).retrieve().toBodilessEntity();
    }
}