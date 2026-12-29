package com.sharemate.item;

import com.sharemate.user.User;
import com.sharemate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class ItemRepositoryTest {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void search_whenTextMatches_returnsOnlyAvailableItems() {
        User owner = userRepository.save(new User("Anna", "anna@mail.com"));
        itemRepository.save(new Item("Дрель", "Мощная дрель", true, owner, null));
        itemRepository.save(new Item("Дрель старая", "Не работает", false, owner, null));
        itemRepository.save(new Item("Молоток", "Тяжёлый", true, owner, null));

        List<Item> result = itemRepository.search("дрель", PageRequest.of(0, 10));

        assertEquals(1, result.size());
        assertEquals("Дрель", result.get(0).getName());
    }

    @Test
    void search_whenNothingMatches_returnsEmptyList() {
        User owner = userRepository.save(new User("Anna", "anna@mail.com"));
        itemRepository.save(new Item("Дрель", "Мощная дрель", true, owner, null));

        List<Item> result = itemRepository.search("пила", PageRequest.of(0, 10));

        assertTrue(result.isEmpty());
    }

    @Test
    void findByOwner_IdOrderByIdAsc_returnsOnlyOwnersItemsInOrder() {
        User anna = userRepository.save(new User("Anna", "anna@mail.com"));
        User bob = userRepository.save(new User("Bob", "bob@mail.com"));
        itemRepository.save(new Item("Дрель", "Мощная дрель", true, anna, null));
        itemRepository.save(new Item("Молоток", "Тяжёлый", true, bob, null));
        itemRepository.save(new Item("Пила", "Острая", true, anna, null));

        List<Item> result = itemRepository.findByOwner_IdOrderByIdAsc(anna.getId(), PageRequest.of(0, 10));

        assertEquals(2, result.size());
        assertEquals("Дрель", result.get(0).getName());
        assertEquals("Пила", result.get(1).getName());
    }
}

