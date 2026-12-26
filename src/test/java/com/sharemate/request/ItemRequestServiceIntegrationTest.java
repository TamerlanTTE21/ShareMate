package com.sharemate.request;

import com.sharemate.item.ItemDto;
import com.sharemate.item.ItemService;
import com.sharemate.user.UserDto;
import com.sharemate.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class ItemRequestServiceIntegrationTest {

    @Autowired
    private ItemRequestService itemRequestService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserService userService;

    @Test
    void getRequest_returnsItemsAddedAsAnswer() {
        UserDto requestor = userService.addUser(new UserDto(null, "Anna", "anna@mail.com"));
        UserDto owner = userService.addUser(new UserDto(null, "Bob", "bob@mail.com"));

        ItemRequestCreateDto createDto = new ItemRequestCreateDto();
        createDto.setDescription("Нужна дрель");
        ItemRequestDto request = itemRequestService.addRequest(requestor.getId(), createDto);

        itemService.addItem(new ItemDto(null, "Дрель", "Мощная дрель", true, request.getId()), owner.getId());

        ItemRequestDto result = itemRequestService.getRequest(request.getId(), requestor.getId());

        assertEquals("Нужна дрель", result.getDescription());
        assertEquals(1, result.getItems().size());
        assertEquals("Дрель", result.getItems().get(0).getName());
    }
}
