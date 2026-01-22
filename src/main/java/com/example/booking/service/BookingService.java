package com.example.booking.service;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;

import java.time.LocalDateTime;
import java.util.UUID;

public interface BookingService {

    BookingResponseDto createBooking(BookingRequestDto request);

    void cancelBooking(UUID bookingId);

    void payBooking(UUID bookingId);

    boolean isUnitAvailable(UUID unitId, LocalDateTime startDateTime, LocalDateTime endDateTime);
}
