package com.sharemate.booking;

import com.sharemate.exception.BookingNotFoundException;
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

@WebMvcTest(BookingController.class)
public class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookingService bookingService;

    @Test
    void getBooking_whenBookingExists_returnsOk() throws Exception {
        BookingDto dto = new BookingDto();
        dto.setId(5L);
        dto.setStatus(BookingStatus.WAITING);
        when(bookingService.getBooking(5L, 1L)).thenReturn(dto);

        mockMvc.perform(get("/bookings/5").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void addBooking_whenValid_returnsOk() throws Exception {
        BookingCreateDto createDto = new BookingCreateDto();
        createDto.setItemId(3L);
        createDto.setStart(LocalDateTime.now().plusDays(1));
        createDto.setEnd(LocalDateTime.now().plusDays(2));

        BookingDto result = new BookingDto();
        result.setId(5L);
        result.setStatus(BookingStatus.WAITING);
        when(bookingService.addBooking(any(), eq(1L))).thenReturn(result);

        mockMvc.perform(post("/bookings")
                        .header(Headers.HEADER_ID, 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    void approveBooking_whenApproved_returnsOk() throws Exception {
        BookingDto result = new BookingDto();
        result.setId(5L);
        result.setStatus(BookingStatus.APPROVED);
        when(bookingService.approveBooking(5L, 1L, true)).thenReturn(result);

        mockMvc.perform(patch("/bookings/5")
                        .header(Headers.HEADER_ID, 1L)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void getUserBookings_whenStateGiven_returnsList() throws Exception {
        BookingDto dto = new BookingDto();
        dto.setId(5L);
        dto.setStatus(BookingStatus.WAITING);
        when(bookingService.getUserBookings(1L, BookingState.ALL, 0, 10)).thenReturn(List.of(dto));

        mockMvc.perform(get("/bookings")
                        .header(Headers.HEADER_ID, 1L)
                        .param("state", "ALL")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(5));
    }

    @Test
    void getBooking_whenBookingNotFound_returnsNotFound() throws Exception {
        when(bookingService.getBooking(5L, 1L))
                .thenThrow(new BookingNotFoundException("Бронирование не найдено"));

        mockMvc.perform(get("/bookings/5").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Бронирование не найдено"));
    }

    @Test
    void getOwnerBookings_whenParamsGiven_returnsList() throws Exception {
        BookingDto dto = new BookingDto();
        dto.setId(5L);
        dto.setStatus(BookingStatus.WAITING);
        when(bookingService.getOwnerBookings(1L, BookingState.WAITING, 0, 10)).thenReturn(List.of(dto));

        mockMvc.perform(get("/bookings/owner")
                        .header(Headers.HEADER_ID, 1L)
                        .param("state", "WAITING")
                        .param("from", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].status").value("WAITING"));
    }

    @Test
    void getOwnerBookings_whenParamsMissing_usesDefaults() throws Exception {
        when(bookingService.getOwnerBookings(1L, BookingState.ALL, 0, 10)).thenReturn(List.of());

        mockMvc.perform(get("/bookings/owner").header(Headers.HEADER_ID, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(bookingService).getOwnerBookings(1L, BookingState.ALL, 0, 10);
    }
}
