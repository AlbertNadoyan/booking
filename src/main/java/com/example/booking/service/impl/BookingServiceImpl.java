package com.example.booking.service.impl;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Unit;
import com.example.booking.entity.User;
import com.example.booking.entity.enums.BookingStatus;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.UnitRepository;
import com.example.booking.repository.UserRepository;
import com.example.booking.service.BookingService;
import com.example.booking.service.UnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final UnitRepository unitRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Integer> redisTemplate;
    private final UnitService unitService;
    private final String CACHE_KEY = "availableUnitsCount";
    private final TaskScheduler taskScheduler;

    @Override
    public BookingResponseDto createBooking(BookingRequestDto request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Unit unit = unitRepository.findById(request.getUnitId())
                .orElseThrow(() -> new RuntimeException("Unit not found"));

        if (!unitService.isUnitAvailableById(unit.getId(), request.getStartDate(), request.getEndDate())) {
            throw new RuntimeException("Unit is not available for selected dates");
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setUnit(unit);
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaid(false);

        bookingRepository.save(booking);

        redisTemplate.opsForValue().decrement(CACHE_KEY);

        Duration delay = Duration.ofMinutes(1);
        Instant runAt = Instant.now().plus(delay);
        taskScheduler.schedule(() -> autoCancel(booking.getId()), runAt);

        return mapToDto(booking);
    }

    @Override
    public void cancelBooking(UUID bookingId) {
        Optional<Booking> optional = bookingRepository.findById(bookingId);
        if (optional.isEmpty()) return;

        Booking booking = optional.get();
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        redisTemplate.opsForValue().increment(CACHE_KEY);
    }

    @Override
    public void payBooking(UUID bookingId) {
        Optional<Booking> optional = bookingRepository.findById(bookingId);
        if (optional.isEmpty()) return;

        Booking booking = optional.get();
        booking.setPaid(true);
        booking.setStatus(BookingStatus.PAID);
        bookingRepository.save(booking);
    }

    @Override
    public boolean isUnitAvailable(UUID unitId, LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return unitService.isUnitAvailableById(unitId, startDateTime, endDateTime);
    }

    private void autoCancel(UUID bookingId) {
        Optional<Booking> optional = bookingRepository.findById(bookingId);
        if (optional.isEmpty()) return;

        Booking booking = optional.get();
        if (!booking.isPaid() && booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(booking);

            redisTemplate.opsForValue().increment(CACHE_KEY);
        }
    }

    private BookingResponseDto mapToDto(Booking booking) {
        BookingResponseDto dto = new BookingResponseDto();
        dto.setId(booking.getId());
        dto.setUserId(booking.getUser().getId());
        dto.setUnitId(booking.getUnit().getId());
        dto.setStartDate(booking.getStartDate());
        dto.setEndDate(booking.getEndDate());
        dto.setStatus(booking.getStatus().name());
        dto.setPaid(booking.isPaid());
        return dto;
    }
}
