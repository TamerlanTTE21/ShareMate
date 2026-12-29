package com.sharemate.gateway.user;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserClient userClient;

    public UserController(UserClient userClient) {
        this.userClient = userClient;
    }

    @PostMapping
    public Object create(@Valid @RequestBody UserCreateDto dto) {
        return userClient.create(dto);
    }

    @PatchMapping("/{userId}")
    public Object update(@PathVariable Long userId,
                         @Valid @RequestBody UserUpdateDto dto) {
        return userClient.update(userId, dto);
    }

    @GetMapping("/{userId}")
    public Object get(@PathVariable Long userId) {
        return userClient.get(userId);
    }

    @GetMapping
    public Object getAll() {
        return userClient.getAll();
    }

    @DeleteMapping("/{userId}")
    public void delete(@PathVariable Long userId) {
        userClient.delete(userId);
    }
}