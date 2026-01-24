package com.example.booking.service;

import com.example.booking.dto.request.BookingRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Unit;
import com.example.booking.entity.User;
import com.example.booking.entity.enums.BookingStatus;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.UnitRepository;
import com.example.booking.repository.UserRepository;
import com.example.booking.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.TaskScheduler;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UnitService unitService;

    @Mock
    private TaskScheduler taskScheduler;

    @InjectMocks
    private BookingServiceImpl bookingService;

    @Test
    @DisplayName("createBooking should save booking, decrement cache and schedule auto cancel")
    void createBooking_success() {
        User user = createUser();
        Unit unit = createUnit();

        BookingRequestDto dto = new BookingRequestDto();
        dto.setUserId(user.getId());
        dto.setUnitId(unit.getId());
        dto.setStartDate(LocalDateTime.now());
        dto.setEndDate(LocalDateTime.now().plusDays(1));

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(unitRepository.findById(unit.getId())).thenReturn(Optional.of(unit));
        when(unitService.isUnitAvailableById(any(), any(), any())).thenReturn(true);
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BookingResponseDto response = bookingService.createBooking(dto);

        assertEquals(user.getId(), response.getUserId());
        assertEquals(unit.getId(), response.getUnitId());
        assertEquals("PENDING", response.getStatus());
        assertFalse(response.isPaid());

        verify(bookingRepository).save(any(Booking.class));
        verify(unitService).decrementCache();
        verify(taskScheduler).schedule(any(Runnable.class), any(Instant.class));
    }

    @Test
    @DisplayName("createBooking should throw if user not found")
    void createBooking_userNotFound() {
        BookingRequestDto dto = new BookingRequestDto();
        dto.setUserId(UUID.randomUUID());

        when(userRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(dto));
    }

    @Test
    @DisplayName("createBooking should throw if unit not found")
    void createBooking_unitNotFound() {
        User user = createUser();
        BookingRequestDto dto = new BookingRequestDto();
        dto.setUserId(user.getId());
        dto.setUnitId(UUID.randomUUID());

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(unitRepository.findById(any())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(dto));
    }

    @Test
    @DisplayName("createBooking should throw if unit not available")
    void createBooking_unitNotAvailable() {
        User user = createUser();
        Unit unit = createUnit();

        BookingRequestDto dto = new BookingRequestDto();
        dto.setUserId(user.getId());
        dto.setUnitId(unit.getId());
        dto.setStartDate(LocalDateTime.now());
        dto.setEndDate(LocalDateTime.now().plusDays(1));

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(unitRepository.findById(unit.getId())).thenReturn(Optional.of(unit));
        when(unitService.isUnitAvailableById(any(), any(), any())).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> bookingService.createBooking(dto));

        verify(bookingRepository, never()).save(any());
        verify(unitService, never()).decrementCache();
    }

    @Test
    @DisplayName("cancelBooking should set status and increment cache")
    void cancelBooking_success() {
        Booking booking = createBooking();

        when(bookingRepository.findById(booking.getId()))
                .thenReturn(Optional.of(booking));

        bookingService.cancelBooking(booking.getId());

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        verify(bookingRepository).save(booking);
        verify(unitService).incrementCache();
    }

    @Test
    @DisplayName("payBooking should mark booking as paid")
    void payBooking_success() {
        Booking booking = createBooking();

        when(bookingRepository.findById(booking.getId()))
                .thenReturn(Optional.of(booking));

        bookingService.payBooking(booking.getId());

        assertTrue(booking.isPaid());
        assertEquals(BookingStatus.PAID, booking.getStatus());
        verify(bookingRepository).save(booking);
    }

    @Test
    @DisplayName("payBooking should do nothing if booking not found")
    void payBooking_notFound() {
        when(bookingRepository.findById(any()))
                .thenReturn(Optional.empty());

        bookingService.payBooking(UUID.randomUUID());

        verify(bookingRepository, never()).save(any());
    }

    @Test
    @DisplayName("isUnitAvailable should delegate to unitService")
    void isUnitAvailable_proxy() {
        UUID unitId = UUID.randomUUID();

        when(unitService.isUnitAvailableById(any(), any(), any()))
                .thenReturn(true);

        boolean result = bookingService.isUnitAvailable(
                unitId,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(1)
        );

        assertTrue(result);
        verify(unitService).isUnitAvailableById(any(), any(), any());
    }

    private User createUser() {
        User u = new User();
        u.setId(UUID.randomUUID());
        return u;
    }

    private Unit createUnit() {
        Unit u = new Unit();
        u.setId(UUID.randomUUID());
        return u;
    }

    private Booking createBooking() {
        Booking b = new Booking();
        b.setId(UUID.randomUUID());
        b.setStatus(BookingStatus.PENDING);
        b.setPaid(false);
        return b;
    }
}

