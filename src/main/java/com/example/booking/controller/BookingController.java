package com.example.booking.controller;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public BookingResponseDto createBooking(@RequestBody BookingRequestDto request) {
        return bookingService.createBooking(request);
    }

    @DeleteMapping("/{id}")
    public void cancelBooking(@PathVariable UUID id) {
        bookingService.cancelBooking(id);
    }

    @PostMapping("/{id}/pay")
    public void payBooking(@PathVariable UUID id) {
        bookingService.payBooking(id);
    }

    @GetMapping("/available")
    public boolean isUnitAvailable(
            @RequestParam UUID unitId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS") LocalDateTime startDateTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS") LocalDateTime endDateTime
    ) {
        return bookingService.isUnitAvailable(unitId, startDateTime, endDateTime);
    }
}
