package com.sharemate.request;

import com.sharemate.exception.ItemRequestNotFoundException;
import com.sharemate.exception.UserNotFoundException;
import com.sharemate.exception.ValidationException;
import com.sharemate.item.Item;
import com.sharemate.item.ItemMapper;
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


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemRequestServiceImplTest {

    @Mock
    private ItemRequestRepository itemRequestRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ItemRepository itemRepository;

    private ItemRequestServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ItemRequestServiceImpl(itemRequestRepository, userRepository,
                itemRepository, new ItemMapper(), new ItemRequestMapper());
    }

    @Test
    void addRequest_whenUserNotFound_throwsException() {
        ItemRequestCreateDto dto = new ItemRequestCreateDto("Нужна дрель");

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.addRequest(1L, dto));
    }

    @Test
    void addRequest_whenDescriptionIsNull_throwsValidationException() {
        User user = new User("Anna", "anna@mail.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        ItemRequestCreateDto dto = new ItemRequestCreateDto();
        dto.setDescription(null);

        assertThrows(ValidationException.class, () -> service.addRequest(1L, dto));

        verify(itemRequestRepository, never()).save(any());
    }

    @Test
    void addRequest_whenDescriptionIsBlank_throwsValidationException() {
        User user = new User("John", "john@example.com");

        ItemRequestCreateDto dto = new ItemRequestCreateDto("");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class, () -> service.addRequest(1L, dto));

        verify(itemRequestRepository, never()).save(any());
    }

    @Test
    void addRequest_whenDataIsValid_savesRequestAndReturnsDto() {
        User user = new User("John", "john@example.com");

        ItemRequestCreateDto dto = new ItemRequestCreateDto("Нужна дрель");

        ItemRequest saved = new ItemRequest("Нужна дрель", user, LocalDateTime.now());
        saved.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.save(any())).thenReturn(saved);

        ItemRequestDto result = service.addRequest(1L, dto);

        assertEquals(1L, result.getId());
        assertEquals(dto.getDescription(), result.getDescription());
        assertTrue(result.getItems().isEmpty());

        verify(itemRequestRepository).save(any(ItemRequest.class));
    }

    @Test
    void getUserRequests_whenUserNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.getUserRequests(1L));
    }

    @Test
    void getUserRequests_whenNoRequests_returnsEmptyList() {
        User user = new User("John", "john@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.findByRequestor_IdOrderByCreatedDesc(1L)).thenReturn(List.of());

        List<ItemRequestDto> result = service.getUserRequests(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    void getUserRequests_whenRequestHasAnswers_returnsRequestWithItems() {
        User user = new User("John", "john@example.com");

        ItemRequest request = new ItemRequest("Нужна дрель", user, LocalDateTime.now());
        request.setId(5L);

        Item answer = new Item("Дрель", "Ударная", true, user, 5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.findByRequestor_IdOrderByCreatedDesc(1L)).thenReturn(List.of(request));
        when(itemRepository.findByRequest(5L)).thenReturn(List.of(answer));

        List<ItemRequestDto> result = service.getUserRequests(1L);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
        assertEquals("Дрель", result.get(0).getItems().get(0).getName());
    }

    @Test
    void getRequest_whenUserNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.getRequest(5L, 1L));
    }

    @Test
    void getRequest_whenRequestNotFound_throwsException() {
        User user = new User("John", "john@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(ItemRequestNotFoundException.class, () -> service.getRequest(5L, 1L));
    }

    @Test
    void getRequest_whenRequestExists_returnsRequestWithItems() {
        User user = new User("John", "john@example.com");

        ItemRequest request = new ItemRequest("Нужна дрель", user, LocalDateTime.now());
        request.setId(5L);

        Item answer = new Item("Дрель", "Ударная", true, user, 5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(itemRepository.findByRequest(5L)).thenReturn(List.of(answer));

        ItemRequestDto result = service.getRequest(5L, 1L);

        assertEquals(5L, result.getId());
        assertEquals(1, result.getItems().size());
        assertEquals("Дрель", result.getItems().get(0).getName());
    }

    @Test
    void getAllRequests_whenUserNotFound_throwsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.getAllRequests(1L, 0, 10));
    }

    @Test
    void getAllRequests_whenFromIsNegative_throwsValidationException() {
        User user = new User("John", "john@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(ValidationException.class, () -> service.getAllRequests(1L, -1, 10));

        verify(itemRequestRepository, never()).findByRequestor_IdNotOrderByCreatedDesc(any(), any());
    }

    @Test
    void getAllRequests_whenRequestsExist_returnsRequestsWithItems() {
        User user = new User("John", "john@example.com");
        User other = new User("Anna", "anna@example.com");

        ItemRequest request = new ItemRequest("Нужна дрель", other, LocalDateTime.now());
        request.setId(5L);

        Item answer = new Item("Дрель", "Ударная", true, user, 5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(itemRequestRepository.findByRequestor_IdNotOrderByCreatedDesc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of(request));
        when(itemRepository.findByRequest(5L)).thenReturn(List.of(answer));

        List<ItemRequestDto> result = service.getAllRequests(1L, 0, 10);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getItems().size());
        assertEquals("Дрель", result.get(0).getItems().get(0).getName());
    }
}
