package com.example.booking.controller;

import com.example.booking.dto.request.UnitRequestDto;
import com.example.booking.dto.response.UnitResponseDto;
import com.example.booking.service.UnitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UnitController.class)
class UnitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UnitService unitService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("POST /api/units should create unit")
    void createUnit_success() throws Exception {
        UnitRequestDto dto = new UnitRequestDto();
        dto.setNumberOfRooms(2);
        dto.setType("flat");
        dto.setFloor(1);
        dto.setCost(BigDecimal.valueOf(100));

        UnitResponseDto response = new UnitResponseDto();
        response.setId(UUID.randomUUID());
        response.setNumberOfRooms(2);
        response.setType("FLAT");

        when(unitService.createUnit(any())).thenReturn(response);

        mockMvc.perform(post("/api/units")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numberOfRooms").value(2))
                .andExpect(jsonPath("$.type").value("FLAT"));
    }

    @Test
    @DisplayName("GET /api/units should return filtered units")
    void getUnits_success() throws Exception {
        UnitResponseDto dto = new UnitResponseDto();
        dto.setId(UUID.randomUUID());
        dto.setNumberOfRooms(2);

        Page<UnitResponseDto> page =
                new PageImpl<>(List.of(dto));

        when(unitService.findUnits(any(), any(), any(),
                any(), any(), any(), any(), any()))
                .thenReturn(page);

        mockMvc.perform(get("/api/units")
                        .param("numberOfRooms", "2")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].numberOfRooms").value(2));
    }

    @Test
    @DisplayName("GET /api/units/available-count")
    void getAvailableUnitsCount() throws Exception {
        when(unitService.getAvailableUnitsCount()).thenReturn(5);

        mockMvc.perform(get("/api/units/available-count"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }
}

