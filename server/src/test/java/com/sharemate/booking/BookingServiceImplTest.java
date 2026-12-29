package com.sharemate.booking;

import com.sharemate.exception.*;
import com.sharemate.item.Item;
import com.sharemate.item.ItemRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private UserRepository userRepository;

    private BookingServiceImpl service;

    @BeforeEach
    public void setUp() {
        service = new BookingServiceImpl(bookingRepository, new BookingMapper(), itemRepository, userRepository);
    }

    @Test
    void addBooking_whenUserNotFound_throwsException() {
        BookingCreateDto dto = new BookingCreateDto(10L,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.addBooking(dto, 1L));
    }

    @Test
    void addBooking_whenItemNotAvailable_throwsValidationException() {
        User booker = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", false, owner, null);
        item.setId(10L);
        BookingCreateDto dto = new BookingCreateDto(10L,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ValidationException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void addBooking_whenEndIsBeforeStart_throwsValidationException() {
        User booker = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        BookingCreateDto dto = new BookingCreateDto(10L,
                LocalDateTime.now().plusDays(2), LocalDateTime.now().plusDays(1));

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ValidationException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void addBooking_whenItemNotFound_throwsException() {
        User booker = new User(1L, "John", "john@example.com");
        BookingCreateDto dto = new BookingCreateDto(10L,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));
        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ItemNotFoundException.class, () -> service.addBooking(dto, 1L));
    }

    @Test
    void addBooking_whenDatesAreNull_throwsValidationException() {
        User booker = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        BookingCreateDto dto = new BookingCreateDto(10L, null, null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ValidationException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void addBooking_whenBookerIsOwner_throwsItemNotFoundException() {
        User owner = new User(1L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        BookingCreateDto dto = new BookingCreateDto(10L,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2));

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        assertThrows(ItemNotFoundException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void addBooking_whenDataIsValid_savesBookingWithWaitingStatus() {
        User booker = new User(1L, "John", "john@example.com");
        User owner = new User(2L, "Anna", "anna@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(2);
        BookingCreateDto dto = new BookingCreateDto(10L, start, end);

        Booking saved = new Booking(item, booker, start, end, BookingStatus.WAITING);
        saved.setId(5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));
        when(bookingRepository.save(any(Booking.class))).thenReturn(saved);

        BookingDto result = service.addBooking(dto, 1L);

        assertEquals(5L, result.getId());
        assertEquals(BookingStatus.WAITING, result.getStatus());
        assertEquals("Дрель", result.getItem().getName());

        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void addBooking_whenStartIsNull_throwsValidationException() {
        User booker = new User("Booker", "booker@mail.com");
        User owner = new User("Owner", "owner@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));

        BookingCreateDto dto = new BookingCreateDto();
        dto.setItemId(3L);
        dto.setStart(null);
        dto.setEnd(LocalDateTime.now().plusDays(2));

        assertThrows(ValidationException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void addBooking_whenEndIsNull_throwsValidationException() {
        User booker = new User("Booker", "booker@mail.com");
        User owner = new User("Owner", "owner@mail.com");
        Item item = new Item("Дрель", "Мощная дрель", true, owner, null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(booker));
        when(itemRepository.findById(3L)).thenReturn(Optional.of(item));

        BookingCreateDto dto = new BookingCreateDto();
        dto.setItemId(3L);
        dto.setStart(LocalDateTime.now().plusDays(1));
        dto.setEnd(null);

        assertThrows(ValidationException.class, () -> service.addBooking(dto, 1L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void approveBooking_whenApprovedIsNull_throwsValidationException() {
        assertThrows(ValidationException.class, () -> service.approveBooking(5L, 2L, null));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void approveBooking_whenBookingNotFound_throwsException() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> service.approveBooking(5L, 2L, true));
    }

    @Test
    void approveBooking_whenUserIsNotOwner_throwsNotOwnerException() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(createBooking()));

        assertThrows(BookingNotFoundException.class, () -> service.approveBooking(5L, 3L, true));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void approveBooking_whenBookingAlreadyProcessed_throwsValidationException() {
        Booking booking = createBooking();
        booking.setStatus(BookingStatus.APPROVED);

        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));

        assertThrows(ValidationException.class, () -> service.approveBooking(5L, 2L, true));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void approveBooking_whenOwnerApproves_setsStatusApproved() {
        Booking  booking = createBooking();
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingDto result = service.approveBooking(5L, 2L, true);

        assertEquals(BookingStatus.APPROVED, result.getStatus());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void approveBooking_whenOwnerRejects_setsStatusRejected() {
        Booking  booking = createBooking();
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        BookingDto result = service.approveBooking(5L, 2L, false);

        assertEquals(BookingStatus.REJECTED, result.getStatus());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void getBooking_whenBookingNotFound_throwsException() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(BookingNotFoundException.class, () -> service.getBooking(5L, 1L));
    }

    @Test
    void getBooking_whenUserIsStranger_throwsException() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(createBooking()));

        assertThrows(BookingNotFoundException.class, () -> service.getBooking(5L, 3L));
    }

    @Test
    void getBooking_whenUserIsBooker_returnsDto() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(createBooking()));

        BookingDto result = service.getBooking(5L, 1L);

        assertEquals(5L, result.getId());
        assertEquals("Дрель", result.getItem().getName());
    }

    @Test
    void getBooking_whenUserIsOwner_returnsDto() {
        when(bookingRepository.findById(5L)).thenReturn(Optional.of(createBooking()));

        BookingDto result = service.getBooking(5L, 2L);

        assertEquals(5L, result.getId());
        assertEquals("Дрель", result.getItem().getName());
    }

    @Test
    void getUserBookings_whenStateIsPast_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdAndEndIsBeforeOrderByStartDesc(
                eq(1L), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.PAST, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getUserBookings_whenStateIsCurrent_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(
                eq(1L), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.CURRENT, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getUserBookings_whenStateIsFuture_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdAndStartIsAfterOrderByStartDesc(
                eq(1L), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.FUTURE, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getUserBookings_whenStateIsWaiting_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdAndStatusOrderByStartDesc(
                eq(1L), eq(BookingStatus.WAITING), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.WAITING, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getUserBookings_whenStateIsRejected_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdAndStatusOrderByStartDesc(
                eq(1L), eq(BookingStatus.REJECTED), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.REJECTED, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getUserBookings_whenUserNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> service.getUserBookings(1L, BookingState.ALL, 0, 10));
    }

    @Test
    void getUserBookings_whenFromIsNegative_throwsValidationException() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(new User(1L, "John", "john@example.com")));

        assertThrows(ValidationException.class,
                () -> service.getUserBookings(1L, BookingState.ALL, -1, 10));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void getUserBookings_whenStateIsAll_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(1L)).thenReturn(Optional.of(booking.getBooker()));
        when(bookingRepository.findByBooker_IdOrderByStartDesc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getUserBookings(1L, BookingState.ALL, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenUserNotFound_throwsException() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> service.getOwnerBookings(2L, BookingState.ALL, 0, 10));
    }

    @Test
    void getOwnerBookings_whenFromIsNegative_throwsValidationException() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(new User(2L, "Anna", "anna@example.com")));

        assertThrows(ValidationException.class,
                () -> service.getOwnerBookings(2L, BookingState.ALL, -1, 10));

        verifyNoInteractions(bookingRepository);
    }

    @Test
    void getOwnerBookings_whenStateIsAll_returnsBookings() {
        Booking booking = createBooking();
        User owner = booking.getItem().getOwner();
        when(userRepository.findById(2L)).thenReturn(Optional.of(owner));
        when(bookingRepository.findByItem_Owner_IdOrderByStartDesc(eq(2L), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.ALL, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenStateIsPast_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(2L)).thenReturn(Optional.of(booking.getItem().getOwner()));
        when(bookingRepository.findByItem_Owner_IdAndEndIsBeforeOrderByStartDesc(
                eq(2L), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.PAST, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenStateIsCurrent_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(2L)).thenReturn(Optional.of(booking.getItem().getOwner()));
        when(bookingRepository.findByItem_Owner_IdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(
                eq(2L), any(LocalDateTime.class), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.CURRENT, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenStateIsFuture_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(2L)).thenReturn(Optional.of(booking.getItem().getOwner()));
        when(bookingRepository.findByItem_Owner_IdAndStartIsAfterOrderByStartDesc(
                eq(2L), any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.FUTURE, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenStateIsWaiting_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(2L)).thenReturn(Optional.of(booking.getItem().getOwner()));
        when(bookingRepository.findByItem_Owner_IdAndStatusOrderByStartDesc(
                eq(2L), eq(BookingStatus.WAITING), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.WAITING, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    @Test
    void getOwnerBookings_whenStateIsRejected_returnsBookings() {
        Booking booking = createBooking();
        when(userRepository.findById(2L)).thenReturn(Optional.of(booking.getItem().getOwner()));
        when(bookingRepository.findByItem_Owner_IdAndStatusOrderByStartDesc(
                eq(2L), eq(BookingStatus.REJECTED), any(Pageable.class)))
                .thenReturn(List.of(booking));

        List<BookingDto> result = service.getOwnerBookings(2L, BookingState.REJECTED, 0, 10);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getId());
    }

    private Booking createBooking() {
        User owner = new User(2L, "Anna", "anna@example.com");
        User booker = new User(1L, "John", "john@example.com");
        Item item = new Item("Дрель", "Ударная", true, owner, null);
        item.setId(10L);
        Booking booking = new Booking(item, booker, LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2), BookingStatus.WAITING);
        booking.setId(5L);
        return booking;
    }
}
