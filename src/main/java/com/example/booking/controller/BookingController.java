package com.example.booking.controller;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bookings")
@Tag(name = "Booking", description = "Booking logic")
public class BookingController {

    private final BookingService bookingService;

    @Operation(
            summary = "Create a new booking",
            description = "Creates a new booking for a unit by a user. The booking is initially PENDING. Auto-cancel runs after 15 minute if not paid."
    )
    @PostMapping
    public BookingResponseDto createBooking(@RequestBody BookingRequestDto request) {
        return bookingService.createBooking(request);
    }

    @Operation(
            summary = "Cancel a booking",
            description = "Cancels a booking by its ID. If the booking is currently active, the cached available units count is incremented."
    )
    @DeleteMapping("/{id}")
    public void cancelBooking(@PathVariable UUID id) {
        bookingService.cancelBooking(id);
    }

    @Operation(
            summary = "Pay for a booking",
            description = "Marks a booking as PAID. Paid bookings are not auto-cancelled."
    )
    @PostMapping("/{id}/pay")
    public void payBooking(@PathVariable UUID id) {
        bookingService.payBooking(id);
    }

    @Operation(
            summary = "Check unit availability",
            description = "Returns true if the unit is available for the given date range."
    )
    @GetMapping("/available")
    public boolean isUnitAvailable(
            @RequestParam UUID unitId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS") LocalDateTime startDateTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSSSSS") LocalDateTime endDateTime
    ) {
        return bookingService.isUnitAvailable(unitId, startDateTime, endDateTime);
    }
}
