package com.sharemate.item;

import com.sharemate.exception.ItemNotFoundException;
import com.sharemate.util.Headers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ItemController.class)
 class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ItemService itemService;

    @Test
    void getItem_whenItemExists_returnsOk() throws Exception {
        ItemDetailsDto dto = new ItemDetailsDto(3L, "Дрель", "Мощная дрель", true, null, null, List.of());
        when(itemService.getItem(3L, 1L)).thenReturn(dto);

        mockMvc.perform(get("/items/3").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void getItem_whenItemNotFound_returnsNotFound() throws Exception {
        when(itemService.getItem(3L, 1L))
                .thenThrow(new ItemNotFoundException("Вещь не найдена"));

        mockMvc.perform(get("/items/3").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isNotFound());
    }

    @Test
    void addItem_whenValid_returnsOk() throws Exception {
        ItemDto createDto = new ItemDto();
        createDto.setName("Дрель");
        createDto.setDescription("Мощная дрель");
        createDto.setAvailable(true);

        ItemDto result = new ItemDto(3L, "Дрель", "Мощная дрель", true, null);
        when(itemService.addItem(any(), eq(1L))).thenReturn(result);

        mockMvc.perform(post("/items")
                        .header(Headers.HEADER_ID, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    void searchItems_whenTextGiven_returnsList() throws Exception {
        ItemDto item = new ItemDto(3L, "Дрель", "Мощная дрель", true, null);
        when(itemService.searchItems("дрель", 0, 10)).thenReturn(List.of(item));

        mockMvc.perform(get("/items/search")
                        .param("text", "дрель")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Дрель"));
    }

    @Test
    void updateItem_whenValid_returnsOk() throws Exception {
        ItemDto updateDto = new ItemDto();
        updateDto.setName("Дрель новая");

        ItemDto result = new ItemDto(3L, "Дрель новая", "Мощная дрель", true, null);
        when(itemService.updateItem(eq(3L), any(), eq(1L))).thenReturn(result);

        mockMvc.perform(patch("/items/3")
                        .header(Headers.HEADER_ID, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Дрель новая"));
    }

    @Test
    void addComment_whenValid_returnsOk() throws Exception {
        CommentCreateDto createDto = new CommentCreateDto();
        createDto.setText("Отличная дрель");

        CommentDto result = new CommentDto(7L, "Отличная дрель", "Anna", LocalDateTime.now());
        when(itemService.addComment(eq(3L), eq(1L), any())).thenReturn(result);

        mockMvc.perform(post("/items/3/comment")
                        .header(Headers.HEADER_ID, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.text").value("Отличная дрель"));
    }
}
