package com.sharemate.item;

import com.sharemate.user.User;
import com.sharemate.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class CommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByItem_Id_returnsOnlyCommentsOfThatItem() {
        User owner = userRepository.save(new User("Owner", "owner@mail.com"));
        User author = userRepository.save(new User("Anna", "anna@mail.com"));
        Item drill = itemRepository.save(new Item("Дрель", "Мощная дрель", true, owner, null));
        Item hammer = itemRepository.save(new Item("Молоток", "Тяжёлый", true, owner, null));
        commentRepository.save(new Comment("Отличная дрель", drill, author, LocalDateTime.now()));
        commentRepository.save(new Comment("Хороший молоток", hammer, author, LocalDateTime.now()));

        List<Comment> result = commentRepository.findByItem_Id(drill.getId());

        assertEquals(1, result.size());
        assertEquals("Отличная дрель", result.get(0).getText());
    }

    @Test
    void findByItem_Id_whenNoComments_returnsEmptyList() {
        User owner = userRepository.save(new User("Owner", "owner@mail.com"));
        Item drill = itemRepository.save(new Item("Дрель", "Мощная дрель", true, owner, null));

        List<Comment> result = commentRepository.findByItem_Id(drill.getId());

        assertTrue(result.isEmpty());
    }
}
