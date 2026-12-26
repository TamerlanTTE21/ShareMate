package com.sharemate.user;

import com.sharemate.exception.DuplicateEmailException;
import com.sharemate.exception.UserNotFoundException;
import com.sharemate.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(new UserMapper(), userRepository);
    }

    @Test
    void getUser_whenUserExists_ReturnsDto() {
        User user = new User(1L, "John", "john@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDto result = userService.getUser(1L);

        assertEquals(1L, result.getId());
        assertEquals("John", result.getName());
        assertEquals("john@example.com", result.getEmail());
    }

    @Test
    void getUser_whenUserNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUser(1L));
    }

    @Test
    void getAllUsers_whenUsersExist_returnsAll() {
        when(userRepository.findAll()).thenReturn(List.of(
                new User("Anna", "anna@mail.com"),
                new User("Bob", "bob@mail.com")));

        List<UserDto> result = userService.getAllUsers();

        assertEquals(2, result.size());
    }

    @Test
    void getAllUsers_whenNoUsers_returnsEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserDto> result = userService.getAllUsers();

        assertTrue(result.isEmpty());
    }

    @Test
    void addUser_whenEmailIsNull_throwsValidationException() {
        UserDto dto = new UserDto(null, "Anna", null);

        assertThrows(ValidationException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenEmailIsBlank_throwsValidationException() {
        UserDto dto = new UserDto(null, "Anna", "   ");

        assertThrows(ValidationException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenEmailHasNoAtSign_throwsValidationException() {
        UserDto dto = new UserDto(null, "Anna", "anna.mail.com");

        assertThrows(ValidationException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenEmailAlreadyExists_throwsException() {
        UserDto dto = new UserDto(null, "John", "john@example.com");
        User existing = new User(2L, "Other", "john@example.com");
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateEmailException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenNameIsNull_throwsValidationException() {
        UserDto dto = new UserDto(null, null, "anna@mail.com");

        assertThrows(ValidationException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenNameIsBlank_throwsValidationException() {
        UserDto dto = new UserDto(null, "   ", "anna@mail.com");

        assertThrows(ValidationException.class, () -> userService.addUser(dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void addUser_whenDataIsValid_savesUserAndReturnsDto() {
        UserDto dto = new UserDto(null, "John", "john@example.com");
        User saved = new User(1L, "John", "john@example.com");
        when(userRepository.save(any(User.class))).thenReturn(saved);

        UserDto result = userService.addUser(dto);

        assertEquals(1L, result.getId());
        assertEquals("John", result.getName());
        assertEquals("john@example.com", result.getEmail());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deleteUser_callsRepositoryDelete() {
        userService.deleteUser(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void updateUser_whenOnlyNameProvided_updatesNameAndKeepsEmail() {
        User existing = new User(1L, "Old", "old@example.com");
        UserDto dto = new UserDto(null, "New", null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenReturn(existing);

        UserDto result = userService.updateUser(1L, dto);

        assertEquals("New", result.getName());
        assertEquals("old@example.com",  result.getEmail());
    }

    @Test
    void updateUser_whenEmailBelongsToAnotherUser_throwsDuplicateEmailException() {
        User user = new User("Anna", "anna@mail.com");
        user.setId(1L);
        User other = new User("Bob", "bob@mail.com");
        other.setId(2L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("bob@mail.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateEmailException.class,
                () -> userService.updateUser(1L, new UserDto(null, null, "bob@mail.com")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_whenEmailBelongsToSameUser_savesWithoutError() {
        User user = new User("Anna", "anna@mail.com");
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("anna@mail.com")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.updateUser(1L, new UserDto(null, null, "anna@mail.com"));

        verify(userRepository).save(user);
    }

    @Test
    void updateUser_whenOnlyNameGiven_doesNotCheckEmail() {
        User user = new User("Anna", "anna@mail.com");
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.updateUser(1L, new UserDto(null, "Anna Smith", null));

        assertEquals("Anna Smith", user.getName());
        verify(userRepository, never()).findByEmail(any());
    }

    @Test
    void updateUser_whenEmailTakenByAnotherUser_throwsException() {
        User existing = new User(1L, "Old", "old@example.com");
        User other = new User(2L, "Other", "taken@example.com");
        UserDto dto = new UserDto(null, null, "taken@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateEmailException.class, () -> userService.updateUser(1L, dto));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_whenNameIsBlank_throwsValidationException() {
        User user = new User("Anna", "anna@mail.com");
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class,
                () -> userService.updateUser(1L, new UserDto(null, "  ", null)));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_whenEmailHasNoAtSign_throwsValidationException() {
        User user = new User("Anna", "anna@mail.com");
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class,
                () -> userService.updateUser(1L, new UserDto(null, null, "bad-email")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_whenNameAndEmailProvided_updatesBoth() {
        User existing = new User(1L, "Old", "old@example.com");
        UserDto dto = new UserDto(null, "New", "new@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenReturn(existing);

        UserDto result = userService.updateUser(1L, dto);

        assertEquals("New", result.getName());
        assertEquals("new@example.com", result.getEmail());
    }

    @Test
    void updateUser_whenUserNotFound_throwsUserNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.updateUser(99L, new UserDto(null, "Anna", null)));

        verify(userRepository, never()).save(any());
    }
}
