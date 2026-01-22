package com.example.booking.controller;

import com.example.booking.dto.request.UnitRequestDto;
import com.example.booking.dto.response.UnitResponseDto;
import com.example.booking.service.UnitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/units")
@Tag(name = "Units", description = "Manage accommodation Units")
public class UnitController {

    private final UnitService unitService;
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;

    @Operation(
            summary = "Create a new unit",
            description = "Creates a new accommodation unit with rooms, type, floor and price"
    )
    @PostMapping
    public UnitResponseDto createUnit(@RequestBody UnitRequestDto request) {
        return unitService.createUnit(request);
    }


    @Operation(
            summary = "Get units with filters",
            description = "Returns a paginated list of units with optional filtering by parameters and availability"
    )
    @GetMapping
    public Page<UnitResponseDto> getUnits(
            @RequestParam(required = false) Integer numberOfRooms,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) BigDecimal minCost,
            @RequestParam(required = false) BigDecimal maxCost,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
            LocalDateTime startDateTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS")
            LocalDateTime endDateTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

        return unitService.findUnits(numberOfRooms, type, floor, startDateTime, endDateTime, minCost, maxCost, pageable);
    }


    @Operation(
            summary = "Get available units count",
            description = "Returns total number of available units (cached in Redis)"
    )
    @GetMapping("/available-count")
    public int getAvailableUnitsCount() {
        return unitService.getAvailableUnitsCount();
    }
}
