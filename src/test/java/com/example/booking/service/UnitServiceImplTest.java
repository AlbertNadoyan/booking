package com.example.booking.service;

import com.example.booking.constants.CacheKeys;
import com.example.booking.dto.request.UnitRequestDto;
import com.example.booking.dto.response.UnitResponseDto;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Unit;
import com.example.booking.entity.enums.UnitType;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.UnitRepository;
import com.example.booking.service.impl.UnitServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnitServiceImplTest {

    @Mock
    private UnitRepository unitRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RedisTemplate<String, Integer> redisTemplate;

    @Mock
    private ValueOperations<String, Integer> valueOperations;

    @InjectMocks
    private UnitServiceImpl unitService;

    @Test
    @DisplayName("createUnit should save unit, apply markup and increment cache")
    void createUnit_success() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        UnitRequestDto dto = new UnitRequestDto();
        dto.setNumberOfRooms(2);
        dto.setType("flat");
        dto.setFloor(3);
        dto.setDescription("Nice flat");
        dto.setCost(BigDecimal.valueOf(100));

        Unit saved = new Unit();
        saved.setId(UUID.randomUUID());
        saved.setNumberOfRooms(2);
        saved.setType(UnitType.FLAT);
        saved.setFloor(3);
        saved.setDescription("Nice flat");
        saved.setCost(BigDecimal.valueOf(115));

        when(unitRepository.save(any(Unit.class))).thenReturn(saved);
        when(bookingRepository.findByUnitIdAndStatusIn(any(), any()))
                .thenReturn(List.of());

        UnitResponseDto result = unitService.createUnit(dto);

        assertEquals(BigDecimal.valueOf(115), result.getCost());
        verify(unitRepository).save(any(Unit.class));
        verify(valueOperations).increment(CacheKeys.AVAILABLE_UNITS);
    }


    @Test
    @DisplayName("findUnits should filter by rooms and availability")
    void findUnits_filterAndAvailability() {
        Unit u1 = createUnit(2, UnitType.FLAT, 1, BigDecimal.valueOf(100));
        Unit u2 = createUnit(3, UnitType.HOME, 2, BigDecimal.valueOf(200));

        when(unitRepository.findAll()).thenReturn(List.of(u1, u2));
        when(bookingRepository.findByUnitIdAndStatusIn(any(), any()))
                .thenReturn(List.of());

        Page<UnitResponseDto> page = unitService.findUnits(
                2, null, null,
                null, null,
                null, null,
                PageRequest.of(0, 10)
        );

        assertEquals(1, page.getTotalElements());
        assertEquals(2, page.getContent().get(0).getNumberOfRooms());
    }

    @Test
    @DisplayName("isUnitAvailableById should return false if booking overlaps")
    void isUnitAvailable_false_whenOverlap() {
        UUID unitId = UUID.randomUUID();

        Booking booking = new Booking();
        booking.setStartDate(LocalDateTime.now().minusDays(1));
        booking.setEndDate(LocalDateTime.now().plusDays(1));

        when(bookingRepository.findByUnitIdAndStatusIn(eq(unitId), any()))
                .thenReturn(List.of(booking));

        boolean available = unitService.isUnitAvailableById(
                unitId,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );

        assertFalse(available);
    }


    @Test
    @DisplayName("getAvailableUnitsCount should return 0 when cache empty")
    void getAvailableUnitsCount_empty() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        when(valueOperations.get(CacheKeys.AVAILABLE_UNITS)).thenReturn(null);

        int count = unitService.getAvailableUnitsCount();

        assertEquals(0, count);
    }

    @Test
    @DisplayName("incrementCache should call redis increment")
    void incrementCache() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        unitService.incrementCache();
        verify(valueOperations).increment(CacheKeys.AVAILABLE_UNITS);
    }

    @Test
    @DisplayName("decrementCache should call redis decrement")
    void decrementCache() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        unitService.decrementCache();
        verify(valueOperations).decrement(CacheKeys.AVAILABLE_UNITS);
    }


    @Test
    @DisplayName("calcCache should calculate available units")
    void calcCache() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        Unit u1 = createUnit(1, UnitType.FLAT, 1, BigDecimal.TEN);
        Unit u2 = createUnit(2, UnitType.HOME, 2, BigDecimal.TEN);

        when(unitRepository.findAll()).thenReturn(List.of(u1, u2));
        when(bookingRepository.findByUnitIdAndStatusIn(any(), any()))
                .thenReturn(List.of());

        unitService.calcCache();

        verify(valueOperations).set(CacheKeys.AVAILABLE_UNITS, 2);
    }

    private Unit createUnit(int rooms, UnitType type, int floor, BigDecimal cost) {
        Unit u = new Unit();
        u.setId(UUID.randomUUID());
        u.setNumberOfRooms(rooms);
        u.setType(type);
        u.setFloor(floor);
        u.setCost(cost);
        return u;
    }

}
