package com.example.booking.service;

import com.example.booking.dto.request.UnitRequestDto;
import com.example.booking.dto.response.UnitResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public interface UnitService {

    void setCache(int value);
    UnitResponseDto createUnit(UnitRequestDto dto);

    Page<UnitResponseDto> findUnits(
            Integer numberOfRooms,
            String type,
            Integer floor,
            LocalDateTime startDate,
            LocalDateTime endDate,
            BigDecimal minCost,
            BigDecimal maxCost,
            Pageable pageable
    );

    boolean isUnitAvailableById(UUID unitId, LocalDateTime startDate, LocalDateTime endDate);

    int getAvailableUnitsCount();

    void incrementCache();

    void decrementCache();
}
