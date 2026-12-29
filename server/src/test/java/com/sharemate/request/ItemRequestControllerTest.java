package com.sharemate.request;

import com.sharemate.exception.ItemRequestNotFoundException;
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

@WebMvcTest(ItemRequestController.class)
public class ItemRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ItemRequestService itemRequestService;

    @Test
    void getRequest_whenRequestExists_returnsOk() throws Exception {
        ItemRequestDto dto = new ItemRequestDto(5L, "Нужна дрель", LocalDateTime.now(), List.of());
        when(itemRequestService.getRequest(5L, 1L)).thenReturn(dto);

        mockMvc.perform(get("/requests/5").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.description").value("Нужна дрель"));
    }

    @Test
    void getRequest_whenRequestNotFound_returnsNotFound() throws Exception {
        when(itemRequestService.getRequest(5L, 1L))
                .thenThrow(new ItemRequestNotFoundException("Запрос не найден"));

        mockMvc.perform(get("/requests/5").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRequest_whenHeaderIsMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/requests/5"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(itemRequestService);
    }

    @Test
    void addRequest_whenValid_returnsOk() throws Exception {
        ItemRequestCreateDto createDto = new ItemRequestCreateDto();
        createDto.setDescription("Нужна дрель");

        ItemRequestDto result = new ItemRequestDto(5L, "Нужна дрель", LocalDateTime.now(), List.of());
        when(itemRequestService.addRequest(eq(1L), any())).thenReturn(result);

        mockMvc.perform(post("/requests")
                        .header(Headers.HEADER_ID, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.description").value("Нужна дрель"));
    }

    @Test
    void getUserRequests_whenRequestsExist_returnsList() throws Exception {
        ItemRequestDto dto = new ItemRequestDto(5L, "Нужна дрель", LocalDateTime.now(), List.of());
        when(itemRequestService.getUserRequests(eq(1L))).thenReturn(List.of(dto));

        mockMvc.perform(get("/requests").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].description").value("Нужна дрель"));
    }

    @Test
    void getAllRequests_whenParamsGiven_returnsList() throws Exception {
        ItemRequestDto dto = new ItemRequestDto(5L, "Нужна дрель", LocalDateTime.now(), List.of());
        when(itemRequestService.getAllRequests(1L, 0, 10)).thenReturn(List.of(dto));

        mockMvc.perform(get("/requests/all")
                        .header(Headers.HEADER_ID, 1L)
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Нужна дрель"));
    }

    @Test
    void getAllRequests_whenParamsMissing_usesDefaults() throws Exception {
        when(itemRequestService.getAllRequests(1L, 0, 10)).thenReturn(List.of());

        mockMvc.perform(get("/requests/all")
                        .header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk());

        verify(itemRequestService).getAllRequests(1L, 0, 10);
    }
}
