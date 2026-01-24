package com.example.booking.controller;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/bookings should create booking")
    void createBooking_success() throws Exception {
        BookingRequestDto dto = new BookingRequestDto();
        dto.setUserId(UUID.randomUUID());
        dto.setUnitId(UUID.randomUUID());
        dto.setStartDate(LocalDateTime.now());
        dto.setEndDate(LocalDateTime.now().plusDays(1));

        BookingResponseDto response = new BookingResponseDto();
        response.setId(UUID.randomUUID());
        response.setStatus("PENDING");

        when(bookingService.createBooking(any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("DELETE /api/bookings/{id}")
    void cancelBooking_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/bookings/{id}", id))
                .andExpect(status().isOk());

        verify(bookingService).cancelBooking(id);
    }

    @Test
    @DisplayName("POST /api/bookings/{id}/pay")
    void payBooking_success() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(post("/api/bookings/{id}/pay", id))
                .andExpect(status().isOk());

        verify(bookingService).payBooking(id);
    }

    @Test
    @DisplayName("GET /api/bookings/available")
    void isUnitAvailable_success() throws Exception {
        UUID unitId = UUID.randomUUID();

        when(bookingService.isUnitAvailable(any(), any(), any()))
                .thenReturn(true);

        mockMvc.perform(get("/api/bookings/available")
                        .param("unitId", unitId.toString())
                        .param("startDateTime", "2026-01-01 10:00:00.000000")
                        .param("endDateTime", "2026-01-02 10:00:00.000000"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}

