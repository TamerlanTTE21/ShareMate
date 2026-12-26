package com.sharemate.booking;

import com.sharemate.item.Item;
import com.sharemate.item.ItemRepository;
import com.sharemate.user.User;
import com.sharemate.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    private final Pageable page = PageRequest.of(0, 10);
    private LocalDateTime now;
    private User owner;
    private User booker;
    private User other;
    private Item item;
    private Item otherItem;

    @BeforeEach
    void setUp() {
        now = LocalDateTime.now();
        owner = userRepository.save(new User("Owner", "owner@mail.com"));
        booker = userRepository.save(new User("Booker", "booker@mail.com"));
        other = userRepository.save(new User("Other", "other@mail.com"));
        item = itemRepository.save(new Item("Дрель", "Мощная дрель", true, owner, null));
        otherItem = itemRepository.save(new Item("Молоток", "Тяжёлый", true, other, null));
    }

    private Booking save(Item item, User booker, long startDays, long endDays, BookingStatus status) {
        return bookingRepository.save(
                new Booking(item, booker, now.plusDays(startDays), now.plusDays(endDays), status));
    }

    @Test
    void findByBooker_IdOrderByStartDesc_returnsOnlyBookersBookingsNewestFirst() {
        Booking past = save(item, booker, -3, -2, BookingStatus.APPROVED);
        Booking future = save(item, booker, 2, 3, BookingStatus.WAITING);
        save(item, other, 5, 6, BookingStatus.WAITING);

        List<Booking> result = bookingRepository.findByBooker_IdOrderByStartDesc(booker.getId(), page);

        assertEquals(2, result.size());
        assertEquals(future.getId(), result.get(0).getId());
        assertEquals(past.getId(), result.get(1).getId());
    }

    @Test
    void findByBooker_IdAndEndIsBefore_returnsOnlyPast() {
        Booking past = save(item, booker, -3, -2, BookingStatus.APPROVED);
        save(item, booker, -1, 1, BookingStatus.APPROVED);
        save(item, booker, 2, 3, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByBooker_IdAndEndIsBeforeOrderByStartDesc(booker.getId(), now, page);

        assertEquals(1, result.size());
        assertEquals(past.getId(), result.get(0).getId());
    }

    @Test
    void findByBooker_IdAndStartIsAfter_returnsOnlyFuture() {
        save(item, booker, -3, -2, BookingStatus.APPROVED);
        save(item, booker, -1, 1, BookingStatus.APPROVED);
        Booking future = save(item, booker, 2, 3, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByBooker_IdAndStartIsAfterOrderByStartDesc(booker.getId(), now, page);

        assertEquals(1, result.size());
        assertEquals(future.getId(), result.get(0).getId());
    }

    @Test
    void findByBooker_IdAndStartIsBeforeAndEndIsAfter_returnsOnlyCurrent() {
        save(item, booker, -3, -2, BookingStatus.APPROVED);
        Booking current = save(item, booker, -1, 1, BookingStatus.APPROVED);
        save(item, booker, 2, 3, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByBooker_IdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(booker.getId(), now, now, page);

        assertEquals(1, result.size());
        assertEquals(current.getId(), result.get(0).getId());
    }

    @Test
    void findByBooker_IdAndStatus_returnsOnlyMatchingStatus() {
        Booking waiting = save(item, booker, 2, 3, BookingStatus.WAITING);
        save(item, booker, 4, 5, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByBooker_IdAndStatusOrderByStartDesc(booker.getId(), BookingStatus.WAITING, page);

        assertEquals(1, result.size());
        assertEquals(waiting.getId(), result.get(0).getId());
    }

    @Test
    void findByItem_Owner_Id_returnsOnlyBookingsOfOwnersItems() {
        Booking mine = save(item, booker, 2, 3, BookingStatus.WAITING);
        save(otherItem, booker, 2, 3, BookingStatus.WAITING);

        List<Booking> result = bookingRepository
                .findByItem_Owner_IdOrderByStartDesc(owner.getId(), page);

        assertEquals(1, result.size());
        assertEquals(mine.getId(), result.get(0).getId());
    }

    @Test
    void findByItem_Owner_IdAndEndIsBefore_returnsOnlyPast() {
        Booking past = save(item, booker, -3, -2, BookingStatus.APPROVED);
        save(item, booker, 2, 3, BookingStatus.APPROVED);
        save(otherItem, booker, -3, -2, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByItem_Owner_IdAndEndIsBeforeOrderByStartDesc(owner.getId(), now, page);

        assertEquals(1, result.size());
        assertEquals(past.getId(), result.get(0).getId());
    }

    @Test
    void findByItem_Owner_IdAndStartIsAfter_returnsOnlyFuture() {
        save(item, booker, -3, -2, BookingStatus.APPROVED);
        Booking future = save(item, booker, 2, 3, BookingStatus.APPROVED);
        save(otherItem, booker, 2, 3, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByItem_Owner_IdAndStartIsAfterOrderByStartDesc(owner.getId(), now, page);

        assertEquals(1, result.size());
        assertEquals(future.getId(), result.get(0).getId());
    }

    @Test
    void findByItem_Owner_IdAndStartIsBeforeAndEndIsAfter_returnsOnlyCurrent() {
        Booking current = save(item, booker, -1, 1, BookingStatus.APPROVED);
        save(item, booker, 2, 3, BookingStatus.APPROVED);
        save(otherItem, booker, -1, 1, BookingStatus.APPROVED);

        List<Booking> result = bookingRepository
                .findByItem_Owner_IdAndStartIsBeforeAndEndIsAfterOrderByStartDesc(owner.getId(), now, now, page);

        assertEquals(1, result.size());
        assertEquals(current.getId(), result.get(0).getId());
    }

    @Test
    void findByItem_Owner_IdAndStatus_returnsOnlyMatchingStatus() {
        save(item, booker, 2, 3, BookingStatus.WAITING);
        Booking rejected = save(item, booker, 4, 5, BookingStatus.REJECTED);

        List<Booking> result = bookingRepository
                .findByItem_Owner_IdAndStatusOrderByStartDesc(owner.getId(), BookingStatus.REJECTED, page);

        assertEquals(1, result.size());
        assertEquals(rejected.getId(), result.get(0).getId());
    }

    @Test
    void findFirstByItem_IdAndStartIsBefore_returnsLatestApprovedPastBooking() {
        save(item, booker, -5, -4, BookingStatus.APPROVED);
        Booking expected = save(item, booker, -3, -2, BookingStatus.APPROVED);
        save(item, booker, -1, 0, BookingStatus.REJECTED);
        save(item, booker, 2, 3, BookingStatus.APPROVED);

        Booking result = bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                item.getId(), now, BookingStatus.APPROVED);

        assertEquals(expected.getId(), result.getId());
    }

    @Test
    void findFirstByItem_IdAndStartIsBefore_whenNoBookings_returnsNull() {
        Booking result = bookingRepository.findFirstByItem_IdAndStartIsBeforeAndStatusOrderByStartDesc(
                item.getId(), now, BookingStatus.APPROVED);

        assertNull(result);
    }

    @Test
    void findFirstByItem_IdAndStartIsAfter_returnsEarliestApprovedFutureBooking() {
        save(item, booker, 1, 2, BookingStatus.WAITING);
        Booking expected = save(item, booker, 3, 4, BookingStatus.APPROVED);
        save(item, booker, 6, 7, BookingStatus.APPROVED);
        save(item, booker, -3, -2, BookingStatus.APPROVED);

        Booking result = bookingRepository.findFirstByItem_IdAndStartIsAfterAndStatusOrderByStartAsc(
                item.getId(), now, BookingStatus.APPROVED);

        assertEquals(expected.getId(), result.getId());
    }

    @Test
    void existsByItemAndBookerAndStatusAndEndBefore_whenFinishedApprovedBooking_returnsTrue() {
        save(item, booker, -3, -2, BookingStatus.APPROVED);

        boolean result = bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndIsBefore(
                item.getId(), booker.getId(), BookingStatus.APPROVED, now);

        assertTrue(result);
    }

    @Test
    void existsByItemAndBookerAndStatusAndEndBefore_whenBookingNotFinished_returnsFalse() {
        save(item, booker, -1, 1, BookingStatus.APPROVED);

        boolean result = bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndIsBefore(
                item.getId(), booker.getId(), BookingStatus.APPROVED, now);

        assertFalse(result);
    }

    @Test
    void existsByItemAndBookerAndStatusAndEndBefore_whenOtherBooker_returnsFalse() {
        save(item, other, -3, -2, BookingStatus.APPROVED);

        boolean result = bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndIsBefore(
                item.getId(), booker.getId(), BookingStatus.APPROVED, now);

        assertFalse(result);
    }
}
