package com.sharemate.request;

import com.sharemate.user.User;
import com.sharemate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class ItemRequestRepositoryTest {

    @Autowired
    private ItemRequestRepository itemRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByRequestor_IdOrderByCreatedDesc_returnsOwnRequestsNewestFirst() {
        User anna = userRepository.save(new User("Anna", "anna@mail.com"));
        User bob = userRepository.save(new User("Bob", "bob@mail.com"));
        LocalDateTime now = LocalDateTime.now();
        itemRequestRepository.save(new ItemRequest("Старый запрос", anna, now.minusDays(2)));
        itemRequestRepository.save(new ItemRequest("Новый запрос", anna, now.minusDays(1)));
        itemRequestRepository.save(new ItemRequest("Чужой запрос", bob, now));

        List<ItemRequest> result = itemRequestRepository.findByRequestor_IdOrderByCreatedDesc(anna.getId());

        assertEquals(2, result.size());
        assertEquals("Новый запрос", result.get(0).getDescription());
        assertEquals("Старый запрос", result.get(1).getDescription());
    }

    @Test
    void findByRequestor_IdOrderByCreatedDesc_whenNoRequests_returnsEmptyList() {
        User anna = userRepository.save(new User("Anna", "anna@mail.com"));

        List<ItemRequest> result = itemRequestRepository.findByRequestor_IdOrderByCreatedDesc(anna.getId());

        assertTrue(result.isEmpty());
    }

    @Test
    void findByRequestor_IdNotOrderByCreatedDesc_returnsOnlyOthersRequestsNewestFirst() {
        User anna = userRepository.save(new User("Anna", "anna@mail.com"));
        User bob = userRepository.save(new User("Bob", "bob@mail.com"));
        LocalDateTime now = LocalDateTime.now();
        itemRequestRepository.save(new ItemRequest("Запрос Анны", anna, now));
        itemRequestRepository.save(new ItemRequest("Старый запрос Боба", bob, now.minusDays(2)));
        itemRequestRepository.save(new ItemRequest("Новый запрос Боба", bob, now.minusDays(1)));

        List<ItemRequest> result =
                itemRequestRepository.findByRequestor_IdNotOrderByCreatedDesc(anna.getId(), PageRequest.of(0, 10));

        assertEquals(2, result.size());
        assertEquals("Новый запрос Боба", result.get(0).getDescription());
    }

    @Test
    void findByRequestor_IdNotOrderByCreatedDesc_respectsPageSize() {
        User anna = userRepository.save(new User("Anna", "anna@mail.com"));
        User bob = userRepository.save(new User("Bob", "bob@mail.com"));
        LocalDateTime now = LocalDateTime.now();
        itemRequestRepository.save(new ItemRequest("Первый", bob, now.minusDays(3)));
        itemRequestRepository.save(new ItemRequest("Второй", bob, now.minusDays(2)));
        itemRequestRepository.save(new ItemRequest("Третий", bob, now.minusDays(1)));

        List<ItemRequest> result =
                itemRequestRepository.findByRequestor_IdNotOrderByCreatedDesc(anna.getId(), PageRequest.of(0, 2));

        assertEquals(2, result.size());
        assertEquals("Третий", result.get(0).getDescription());
        assertEquals("Второй", result.get(1).getDescription());
    }
}
