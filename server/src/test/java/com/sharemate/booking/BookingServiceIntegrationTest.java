package com.sharemate.booking;

import com.sharemate.item.ItemDto;
import com.sharemate.item.ItemService;
import com.sharemate.user.UserDto;
import com.sharemate.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private UserService userService;

    @Test
    void addBooking_thenApprove_changesStatusAndAppearsInLists() {
        UserDto owner = userService.addUser(new UserDto(null, "Owner", "owner@mail.com"));
        UserDto booker = userService.addUser(new UserDto(null, "Booker", "booker@mail.com"));
        ItemDto item = itemService.addItem(new ItemDto(null, "Дрель", "Мощная дрель", true, null), owner.getId());

        BookingCreateDto createDto = new BookingCreateDto();
        createDto.setItemId(item.getId());
        createDto.setStart(LocalDateTime.now().plusDays(1));
        createDto.setEnd(LocalDateTime.now().plusDays(2));

        BookingDto created = bookingService.addBooking(createDto, booker.getId());
        assertEquals(BookingStatus.WAITING, created.getStatus());

        BookingDto approved = bookingService.approveBooking(created.getId(), owner.getId(), true);
        assertEquals(BookingStatus.APPROVED, approved.getStatus());

        List<BookingDto> bookerList = bookingService.getUserBookings(booker.getId(), BookingState.ALL, 0, 10);
        List<BookingDto> ownerList = bookingService.getOwnerBookings(owner.getId(), BookingState.FUTURE, 0, 10);

        assertEquals(1, bookerList.size());
        assertEquals(created.getId(), bookerList.get(0).getId());
        assertEquals(1, ownerList.size());
        assertEquals(BookingStatus.APPROVED, ownerList.get(0).getStatus());
    }
}
