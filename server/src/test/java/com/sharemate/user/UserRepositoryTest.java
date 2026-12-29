package com.sharemate.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByEmail_whenUserExists_returnsUser() {
        User saved = userRepository.save(new User("Anna", "anna@mail.com"));

        Optional<User> result = userRepository.findByEmail("anna@mail.com");

        assertTrue(result.isPresent());
        assertEquals(saved.getId(), result.get().getId());
        assertEquals("Anna", result.get().getName());
    }

    @Test
    void findByEmail_whenUserDoesNotExist_returnsEmpty() {
        userRepository.save(new User("Anna", "anna@mail.com"));

        Optional<User> result = userRepository.findByEmail("other@mail.com");

        assertTrue(result.isEmpty());
    }
}
