package com.sharemate.gateway.item;

import com.sharemate.gateway.util.Headers;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/items")
public class ItemController {
    private final ItemClient itemClient;

    public ItemController(ItemClient itemClient) {
        this.itemClient = itemClient;
    }

    @PostMapping
    public Object create(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @Valid @RequestBody ItemCreateDto dto) {
        return itemClient.create(userId, dto);
    }

    @PatchMapping("/{itemId}")
    public Object update(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @PathVariable Long itemId,
                                         @Valid @RequestBody ItemUpdateDto dto) {
        return itemClient.update(userId, itemId, dto);
    }

    @GetMapping("/{itemId}")
    public Object get(@RequestHeader(Headers.HEADER_ID) Long userId,
                                      @PathVariable Long itemId) {
        return itemClient.get(userId, itemId);
    }

    @GetMapping
    public Object getAll(@RequestHeader(Headers.HEADER_ID) Long userId,
                                         @PositiveOrZero @RequestParam(defaultValue = "0") int from,
                                         @Positive @RequestParam(defaultValue = "10") int size) {
        return itemClient.getAll(userId, from, size);
    }

    @GetMapping("/search")
    public Object search(@RequestParam String text,
                                         @PositiveOrZero @RequestParam(defaultValue = "0") int from,
                                         @Positive @RequestParam(defaultValue = "10") int size) {
        return itemClient.search(text, from, size);
    }

    @PostMapping("/{itemId}/comment")
    public Object addComment(@RequestHeader(Headers.HEADER_ID) Long userId,
                                             @PathVariable Long itemId,
                                             @Valid @RequestBody CommentCreateDto dto) {
        return itemClient.addComment(userId, itemId, dto);
    }
}