package com.example.booking.service.impl;

import com.example.booking.constants.CacheKeys;
import com.example.booking.dto.request.UnitRequestDto;
import com.example.booking.dto.response.BookingResponseDto;
import com.example.booking.dto.response.UnitResponseDto;
import com.example.booking.entity.Booking;
import com.example.booking.entity.Unit;
import com.example.booking.entity.enums.BookingStatus;
import com.example.booking.entity.enums.UnitType;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.UnitRepository;
import com.example.booking.service.UnitService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UnitServiceImpl implements UnitService {

    private final UnitRepository unitRepository;
    private final BookingRepository bookingRepository;
    private final RedisTemplate<String, Integer> redisTemplate;

    @PostConstruct
    public void initCache() {
        calcCache();
    }

    public void calcCache() {
        LocalDateTime now = LocalDateTime.now();

        int count = (int) unitRepository.findAll().stream()
                .filter(u -> isUnitAvailable(u.getId(), now, now))
                .count();

        redisTemplate.opsForValue().set(CacheKeys.AVAILABLE_UNITS, count);
    }

    @Override
    public void setCache(int value){
        redisTemplate.opsForValue().set(CacheKeys.AVAILABLE_UNITS, value);
    }

    @Override
    public UnitResponseDto createUnit(UnitRequestDto dto) {
        Unit unit = new Unit();
        unit.setNumberOfRooms(dto.getNumberOfRooms());
        unit.setType(UnitType.valueOf(dto.getType().toUpperCase()));
        unit.setFloor(dto.getFloor());
        unit.setDescription(dto.getDescription());

        BigDecimal markup = dto.getCost().multiply(BigDecimal.valueOf(0.15));
        unit.setCost(dto.getCost().add(markup));

        Unit saved = unitRepository.save(unit);

        incrementCache();

        return mapToResponseDto(saved, LocalDateTime.now(), LocalDateTime.now());
    }

    @Override
    public Page<UnitResponseDto> findUnits(Integer numberOfRooms, String type, Integer floor, LocalDateTime startDate,
                                           LocalDateTime endDate, BigDecimal minCost, BigDecimal maxCost, Pageable pageable) {
        LocalDateTime start = startDate != null ? startDate : LocalDateTime.now();
        LocalDateTime end = endDate != null ? endDate : start;

        List<UnitResponseDto> filtered = unitRepository.findAll().stream()
                .filter(u -> numberOfRooms == null || u.getNumberOfRooms() == numberOfRooms)
                .filter(u -> type == null || u.getType().name().equalsIgnoreCase(type))
                .filter(u -> floor == null || u.getFloor() == floor)
                .filter(u -> minCost == null || u.getCost().compareTo(minCost) >= 0)
                .filter(u -> maxCost == null || u.getCost().compareTo(maxCost) <= 0)
                .filter(u -> isUnitAvailable(u.getId(), start, end))
                .map(u -> mapToResponseDto(u, start, end))
                .toList();

        int startIdx = (int) pageable.getOffset();
        int endIdx = Math.min(startIdx + pageable.getPageSize(), filtered.size());

        return new PageImpl<>(
                filtered.subList(startIdx, endIdx),
                pageable,
                filtered.size()
        );
    }

    @Override
    public boolean isUnitAvailableById(UUID unitId, LocalDateTime startDate, LocalDateTime endDate) {
        return isUnitAvailable(unitId, startDate, endDate);
    }

    @Override
    public int getAvailableUnitsCount() {
        Integer count = redisTemplate.opsForValue().get(CacheKeys.AVAILABLE_UNITS);
        return count != null ? count : 0;
    }

    private boolean isUnitAvailable(UUID unitId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Booking> bookings = bookingRepository.findByUnitIdAndStatusIn(unitId, List.of(BookingStatus.PENDING, BookingStatus.PAID));
        for (Booking booking : bookings) {
            if (!(endDate.isBefore(booking.getStartDate()) || startDate.isAfter(booking.getEndDate()))) {
                return false;
            }
        }
        return true;
    }

    private UnitResponseDto mapToResponseDto(Unit unit, LocalDateTime start, LocalDateTime end) {
        UnitResponseDto dto = new UnitResponseDto();
        dto.setId(unit.getId());
        dto.setNumberOfRooms(unit.getNumberOfRooms());
        dto.setType(unit.getType().name());
        dto.setFloor(unit.getFloor());
        dto.setDescription(unit.getDescription());
        dto.setCost(unit.getCost());
        dto.setAvailable(isUnitAvailable(unit.getId(), LocalDateTime.now(), LocalDateTime.now()));

        dto.setAvailable(isUnitAvailable(unit.getId(), start, end));

        return dto;
    }

    @Override
    public void incrementCache() {
        redisTemplate.opsForValue().increment(CacheKeys.AVAILABLE_UNITS);
    }

    @Override
    public void decrementCache() {
        redisTemplate.opsForValue().decrement(CacheKeys.AVAILABLE_UNITS);
    }
}
