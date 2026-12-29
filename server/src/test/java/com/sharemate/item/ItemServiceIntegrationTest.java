package com.sharemate.item;

import com.sharemate.user.UserDto;
import com.sharemate.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class ItemServiceIntegrationTest {

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserService userService;

    @Test
    void getAllItemsByOwner_returnsOnlyOwnersItemsWithPagination() {
        UserDto anna = userService.addUser(new UserDto(null, "Anna", "anna@mail.com"));
        UserDto bob = userService.addUser(new UserDto(null, "Bob", "bob@mail.com"));
        itemService.addItem(new ItemDto(null, "Дрель", "Мощная дрель", true, null), anna.getId());
        itemService.addItem(new ItemDto(null, "Пила", "Острая", true, null), anna.getId());
        itemService.addItem(new ItemDto(null, "Молоток", "Тяжёлый", true, null), bob.getId());

        List<ItemDetailsDto> firstPage = itemService.getAllItemsByOwner(anna.getId(), 0, 1);
        List<ItemDetailsDto> all = itemService.getAllItemsByOwner(anna.getId(), 0, 10);

        assertEquals(1, firstPage.size());
        assertEquals("Дрель", firstPage.get(0).getName());
        assertEquals(2, all.size());
        assertEquals("Пила", all.get(1).getName());
    }
}
