package com.sharemate.gateway.request;

import com.sharemate.gateway.util.Headers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/requests")
public class ItemRequestController {
    private final ItemRequestClient itemRequestClient;

    public ItemRequestController(ItemRequestClient itemRequestClient) {
        this.itemRequestClient = itemRequestClient;
    }

    @PostMapping
    public Object create(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @Valid @RequestBody ItemRequestCreateDto dto) {
        return itemRequestClient.create(userId, dto);
    }

    @GetMapping
    public Object getOwn(@RequestHeader(Headers.HEADER_ID) Long userId) {
        return itemRequestClient.getOwn(userId);
    }

    @GetMapping("/all")
    public Object getAll(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @Min(0) @RequestParam(defaultValue = "0") int from,
                                         @Min(1) @RequestParam(defaultValue = "10") int size) {
        return itemRequestClient.getAll(userId, from, size);
    }

    @GetMapping("/{requestId}")
    public Object get(@RequestHeader(Headers.HEADER_ID) Long userId,
                                      @PathVariable Long requestId) {
        return itemRequestClient.get(userId, requestId);
    }
}