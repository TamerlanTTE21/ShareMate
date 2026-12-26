package com.sharemate.item;

import com.sharemate.booking.Booking;
import com.sharemate.booking.BookingRepository;
import com.sharemate.booking.BookingStatus;
import com.sharemate.exception.*;
import com.sharemate.request.ItemRequestRepository;
import com.sharemate.user.User;
import com.sharemate.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceImplTest {

    @Mock
    ItemRepository itemRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private CommentRepository commentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ItemRequestRepository itemRequestRepository;

    private ItemServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ItemServiceImpl(new ItemMapper(), itemRepository, bookingRepository,
                commentRepository, new CommentMapper(), userRepository, itemRequestRepository);
    }

    @Test
    void addItem_whenNameIsNull_throwsValidationException() {
        ItemDto dto = new ItemDto(null, null, "Мощная дрель", true, null);

        assertThrows(ValidationException.class, () -> service.addItem(dto, 1L));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void addItem_whenDescriptionIsNull_throwsValidationException() {
        ItemDto dto = new ItemDto(null, "Дрель", null, true, null);

        assertThrows(ValidationException.class, () -> service.addItem(dto, 1L));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void addItem_whenNameIsBlank_throwsValidationException() {
        ItemDto dto = new ItemDto(null, "", "Ударная", true, null);

        assertThrows(ValidationException.class, () -> service.addItem(dto, 1L));
    }

    @Test
    void addItem_whenDescriptionIsBlank_throwsValidationException() {
        ItemDto dto = new ItemDto(null, "Дрель", "", true, null);

        assertThrows(ValidationException.class, () -> service.addItem(dto, 1L));
    }

    @Test
    void addItem_whenAvailableIsNull_throwsValidationException() {
        ItemDto dto = new ItemDto(null, "Дрель", "Ударная", null, null);

        assertThrows(ValidationException.class, () -> service.addItem(dto, 1L));
    }

    @Test
    void addItem_whenRequestNotFound_throwsException() {
        ItemDto dto = new ItemDto(null, "Дрель", "Ударная", true, 5L);
        when(itemRequestRepository.existsById(5L)).thenReturn(false);

        assertThrows(ItemRequestNotFoundException.class, () -> service.addItem(dto, 1L));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void addItem_whenUserNotFound_throwsException() {
        ItemDto dto = new ItemDto(null, "Дрель", "Ударная", true, null);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.addItem(dto, 1L));
    }

    @Test
    void addItem_whenDataIsValid_savesItemAndReturnsDto() {
        User owner = new User("John", "john@example.com");
        ItemDto dto = new ItemDto(null, "Дрель", "Ударная", true, null);

        Item saved = new Item("Дрель", "Ударная", true, owner, null);
        saved.setId(10L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.save(any(Item.class))).thenReturn(saved);

        ItemDto result = service.addItem(dto, 1L);

        assertEquals(10L, result.getId());
        assertEquals("Дрель", result.getName());
        assertTrue(result.getAvailable());

        verify(itemRepository).save(any(Item.class));
    }

    @Test
    void updateItem_whenItemNotFound_throwsException() {
        ItemDto dto = new ItemDto(null, "Новая", null, null, null);
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ItemNotFoundException.class, () -> service.updateItem(10L, dto, 1L));
    }

    @Test
    void updateItem_whenUserIsNotOwner_throwsNotOwnerException() {
        User owner = new User(2L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        ItemDto dto = new ItemDto(null, "Новая", null, null, null);
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(NotOwnerException.class, () -> service.updateItem(10L, dto, 1L));

        verify(itemRepository, never()).save(any());
    }

    @Test
    void updateItem_whenOnlyNameProvided() {
        User owner = new User(1L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        ItemDto dto = new ItemDto(null, "New", null, null, null);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemDto result = service.updateItem(10L, dto, 1L);

        assertEquals("New", result.getName());
        assertEquals("Ударная", result.getDescription());
        assertTrue(result.getAvailable());
    }

    @Test
    void updateItem_whenOnlyDescriptionAndAvailableGiven_updatesOnlyThem() {
        User owner = new User("Owner", "owner@mail.com");
        owner.setId(1L);
        Item item = new Item("Дрель", "Старое описание", true, owner, null);
        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);

        service.updateItem(3L, new ItemDto(null, null, "Новое описание", false, null), 1L);

        assertEquals("Дрель", item.getName());
        assertEquals("Новое описание", item.getDescription());
        assertFalse(item.getAvailable());
    }

    @Test
    void getItem_whenItemNotFound_throwsException() {
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ItemNotFoundException.class, () -> service.getItem(10L, 1L));
    }

    @Test
    void getItem_whenUserIsNotOwner_returnsItemWithoutBookingDates() {
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        ItemDetailsDto result = service.getItem(10L, 1L);

        assertEquals("Дрель", result.getName());
        assertNull(result.getLastBooking());
        assertNull(result.getNextBooking());
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void getItem_whenUserIsOwner_returnsBookingDates() {
        User owner = new User(1L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        LocalDateTime lastStart = LocalDateTime.now().minusDays(3);
        Booking last = new Booking(null, item, owner, lastStart, lastStart.plusDays(1), BookingStatus.APPROVED);

        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                eq(10L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(last);

        ItemDetailsDto result = service.getItem(10L, 1L);

        assertEquals(lastStart, result.getLastBooking());
        assertNull(result.getNextBooking());
    }

    @Test
    void getItem_whenOwnerAndBookingsAndCommentsExist_returnsDatesAndComments() {
        User owner = new User("Owner", "owner@mail.com");
        owner.setId(1L);
        User booker = new User("Booker", "booker@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        LocalDateTime now = LocalDateTime.now();
        Booking last = new Booking(item, booker, now.minusDays(3), now.minusDays(2), BookingStatus.APPROVED);
        Booking next = new Booking(item, booker, now.plusDays(2), now.plusDays(3), BookingStatus.APPROVED);
        Comment comment = new Comment("Отличная дрель", item, booker, now);

        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));
        when(bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(last);
        when(bookingRepository.findFirstByItem_IdAndStartIsAfterAndStatusOrderByStartAsc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(next);
        when(commentRepository.findByItem_Id(3L)).thenReturn(List.of(comment));

        ItemDetailsDto result = service.getItem(3L, 1L);

        assertEquals(last.getStart(), result.getLastBooking());
        assertEquals(next.getStart(), result.getNextBooking());
        assertEquals(1, result.getComments().size());
    }

    @Test
    void getItem_whenOnlyLastBookingExists_returnsLastDateAndNullNext() {
        User owner = new User("Owner", "owner@mail.com");
        owner.setId(1L);
        User booker = new User("Booker", "booker@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        LocalDateTime now = LocalDateTime.now();
        Booking last = new Booking(item, booker, now.minusDays(3), now.minusDays(2), BookingStatus.APPROVED);

        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));
        when(bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(last);

        ItemDetailsDto result = service.getItem(3L, 1L);

        assertEquals(last.getStart(), result.getLastBooking());
        assertNull(result.getNextBooking());
    }

    @Test
    void getItem_whenOnlyNextBookingExists_returnsNextDateAndNullLast() {
        User owner = new User("Owner", "owner@mail.com");
        owner.setId(1L);
        User booker = new User("Booker", "booker@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        LocalDateTime now = LocalDateTime.now();
        Booking next = new Booking(item, booker, now.plusDays(2), now.plusDays(3), BookingStatus.APPROVED);

        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));
        when(bookingRepository.findFirstByItem_IdAndStartIsAfterAndStatusOrderByStartAsc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(next);

        ItemDetailsDto result = service.getItem(3L, 1L);

        assertNull(result.getLastBooking());
        assertEquals(next.getStart(), result.getNextBooking());
    }

    @Test
    void addComment_whenTextIsNull_throwsValidationException() {
        User author = new User("Anna", "anna@mail.com");
        User owner = new User("Owner", "owner@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));
        CommentCreateDto dto = new CommentCreateDto();
        dto.setText(null);

        assertThrows(ValidationException.class, () -> service.addComment(3L, 1L, dto));

        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_whenUserNotFound_throwsException() {
        CommentCreateDto dto = new CommentCreateDto("Отличная дрель");
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.addComment(10L, 1L, dto));
    }

    @Test
    void addComment_whenItemNotFound_throwsException() {
        User author = new User(1L, "John", "john@example.com");
        CommentCreateDto dto = new CommentCreateDto("Отличная дрель");
        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ItemNotFoundException.class, () -> service.addComment(10L, 1L, dto));
    }

    @Test
    void addComment_whenTextIsBlank_throwsValidationException() {
        User author = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        CommentCreateDto dto = new CommentCreateDto("");

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ValidationException.class, () -> service.addComment(10L, 1L, dto));

        verifyNoInteractions(bookingRepository);
        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_whenUserHasNoFinishedBooking_throwsValidationException() {
        User author = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        CommentCreateDto dto = new CommentCreateDto("Отличная дрель");

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndIsBefore(
                eq(10L), eq(1L), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(false);

        assertThrows(ValidationException.class, () -> service.addComment(10L, 1L, dto));

        verify(commentRepository, never()).save(any());
    }

    @Test
    void addComment_whenDataIsValid_savesItemAndReturnsDto() {
        User author = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        CommentCreateDto dto = new CommentCreateDto("Отличная дрель");

        Comment saved = new Comment("Отличная дрель", item, author, LocalDateTime.now());
        saved.setId(7L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(author));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndIsBefore(
                eq(10L), eq(1L), eq(BookingStatus.APPROVED), any(LocalDateTime.class)))
                .thenReturn(true);
        when(commentRepository.save(any(Comment.class))).thenReturn(saved);

        CommentDto result = service.addComment(10L, 1L, dto);

        assertEquals(7L, result.getId());
        assertEquals("Отличная дрель", result.getText());
        assertEquals("John", result.getAuthorName());

        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void getAllItemsByOwner_whenFromIsNegative_throwsValidationException() {
        assertThrows(ValidationException.class, () -> service.getAllItemsByOwner(1L, -1, 10));

        verifyNoInteractions(itemRepository);
    }

    @Test
    void getAllItemsByOwner_whenNoItems_returnsEmptyList() {
        when(itemRepository.findByOwner_IdOrderByIdAsc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of());

        List<ItemDetailsDto> result = service.getAllItemsByOwner(1L, 0, 10);

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllItemsByOwner_whenItemHasComment_returnsItemWithComment() {
        User owner = new User(1L, "John", "john@example.com");
        User author = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        Comment comment = new Comment("Отлично", item, author, LocalDateTime.now());

        when(itemRepository.findByOwner_IdOrderByIdAsc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of(item));
        when(commentRepository.findByItem_Id(10L)).thenReturn(List.of(comment));

        List<ItemDetailsDto> result = service.getAllItemsByOwner(1L, 0, 10);

        assertEquals(1, result.size());
        assertEquals("Дрель", result.get(0).getName());
        assertEquals(1, result.get(0).getComments().size());
        assertEquals("Anna", result.get(0).getComments().get(0).getAuthorName());
    }

    @Test
    void getAllItemsByOwner_whenItemHasBookings_returnsBookingDates() {
        User owner = new User("Owner", "owner@mail.com");
        owner.setId(1L);
        User booker = new User("Booker", "booker@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        item.setId(3L);
        LocalDateTime now = LocalDateTime.now();
        Booking last = new Booking(item, booker, now.minusDays(3), now.minusDays(2), BookingStatus.APPROVED);
        Booking next = new Booking(item, booker, now.plusDays(2), now.plusDays(3), BookingStatus.APPROVED);

        when(itemRepository.findByOwner_IdOrderByIdAsc(eq(1L), any(Pageable.class))).thenReturn(List.of(item));
        when(bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(last);
        when(bookingRepository.findFirstByItem_IdAndStartIsAfterAndStatusOrderByStartAsc(
                eq(3L), any(LocalDateTime.class), eq(BookingStatus.APPROVED))).thenReturn(next);

        List<ItemDetailsDto> result = service.getAllItemsByOwner(1L, 0, 10);

        assertEquals(1, result.size());
        assertEquals(last.getStart(), result.get(0).getLastBooking());
        assertEquals(next.getStart(), result.get(0).getNextBooking());
    }

    @Test
    void searchItems_whenTextIsNull_returnsEmptyList() {
        List<ItemDto> result = service.searchItems(null, 0, 10);

        assertTrue(result.isEmpty());
        verify(itemRepository, never()).search(any(), any());
    }

    @Test
    void searchItems_whenTextIsBlank_returnsEmptyList() {
        List<ItemDto> result = service.searchItems("   ", 0, 10);

        assertTrue(result.isEmpty());
        verify(itemRepository, never()).search(any(), any());
    }

    @Test
    void searchItems_whenTextIsBlank_returnsEmptyListWithoutQuery() {
        List<ItemDto> result = service.searchItems("  ", 0, 10);

        assertTrue(result.isEmpty());
        verifyNoInteractions(itemRepository);
    }

    @Test
    void searchItems_whenItemsFound_returnsDto() {
        User owner = new User(1L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);

        when(itemRepository.search(eq("дрель"), any(Pageable.class)))
                .thenReturn(List.of(item));

        List<ItemDto> result = service.searchItems("дрель", 0, 10);

        assertEquals(1, result.size());
        assertEquals("Дрель", result.get(0).getName());
    }
}
