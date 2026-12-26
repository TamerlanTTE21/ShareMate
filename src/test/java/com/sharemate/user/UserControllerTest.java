package com.sharemate.user;

import com.sharemate.exception.DuplicateEmailException;
import com.sharemate.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void getUser_whenUserExists_returnsOk() throws Exception {
        UserDto dto = new UserDto(1L, "Anna", "anna@mail.com");
        when(userService.getUser(1L)).thenReturn(dto);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Anna"))
                .andExpect(jsonPath("$.email").value("anna@mail.com"));
    }

    @Test
    void getAllUsers_returnsList() throws Exception {
        UserDto dto = new UserDto(1L, "Anna", "anna@mail.com");
        when(userService.getAllUsers()).thenReturn(List.of(dto));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Anna"));
    }

    @Test
    void deleteUser_whenCalled_returnsOk() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isOk());

        verify(userService).deleteUser(1L);
    }

    @Test
    void addUser_whenValid_returnsOk() throws Exception {
        UserDto createDto = new UserDto(null, "Anna", "anna@mail.com");
        UserDto result = new UserDto(1L, "Anna", "anna@mail.com");
        when(userService.addUser(any())).thenReturn(result);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("anna@mail.com"));
    }

    @Test
    void updateUser_whenValid_returnsOk() throws Exception {
        UserDto updateDto = new UserDto(null, "Anna Smith", null);
        UserDto result = new UserDto(1L, "Anna Smith", "anna@mail.com");
        when(userService.updateUser(eq(1L), any())).thenReturn(result);

        mockMvc.perform(patch("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Anna Smith"))
                .andExpect(jsonPath("$.email").value("anna@mail.com"));
    }

    @Test
    void getUser_whenUserNotFound_returnsNotFound() throws Exception {
        when(userService.getUser(1L)).thenThrow(new UserNotFoundException("Пользователь не найден"));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Пользователь не найден"));
    }

    @Test
    void addUser_whenEmailDuplicate_returnsConflict() throws Exception {
        UserDto createDto = new UserDto(null, "Anna", "anna@mail.com");
        when(userService.addUser(any())).thenThrow(new DuplicateEmailException("Почта уже занята"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Почта уже занята"));
    }
}
