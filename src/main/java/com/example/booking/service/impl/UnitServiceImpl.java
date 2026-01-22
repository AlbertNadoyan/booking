package com.example.booking.service.impl;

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
public class UnitServiceImpl implements UnitService {

    private final UnitRepository unitRepository;
    private final BookingRepository bookingRepository;
    private final RedisTemplate<String, Integer> redisTemplate;

    private static final String AVAILABLE_UNITS_KEY = "availableUnits";

    public UnitServiceImpl(UnitRepository unitRepository, BookingRepository bookingRepository,
                           RedisTemplate<String, Integer> redisTemplate) {
        this.unitRepository = unitRepository;
        this.bookingRepository = bookingRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void initCache() {
        int count = (int) unitRepository.findAll().stream()
                .filter(u -> isUnitAvailable(u.getId(), LocalDateTime.now(), LocalDateTime.now()))
                .count();
        redisTemplate.opsForValue().set(AVAILABLE_UNITS_KEY, count);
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

        return mapToResponseDto(saved);
    }

    @Override
    public Page<UnitResponseDto> findUnits(Integer numberOfRooms, String type, Integer floor, LocalDateTime startDate,
                                           LocalDateTime endDate, BigDecimal minCost, BigDecimal maxCost, Pageable pageable) {
        List<UnitResponseDto> filtered = unitRepository.findAll().stream()
                .filter(u -> numberOfRooms == null || u.getNumberOfRooms() == numberOfRooms)
                .filter(u -> type == null || u.getType().name().equalsIgnoreCase(type))
                .filter(u -> floor == null || u.getFloor() == floor)
                .filter(u -> minCost == null || u.getCost().compareTo(minCost) >= 0)
                .filter(u -> maxCost == null || u.getCost().compareTo(maxCost) <= 0)
                .filter(u -> startDate == null || endDate == null || isUnitAvailable(u.getId(), startDate, endDate))
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), filtered.size());
        List<UnitResponseDto> pageContent = filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    @Override
    public boolean isUnitAvailableById(UUID unitId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Booking> bookings = bookingRepository.findByUnitIdAndStatusIn(unitId, List.of(BookingStatus.PENDING, BookingStatus.PAID));

        return bookings.stream().noneMatch(b ->
                startDate.isBefore(b.getEndDate()) && endDate.isAfter(b.getStartDate())
        );
    }

    @Override
    public int getAvailableUnitsCount() {
        Integer count = redisTemplate.opsForValue().get(AVAILABLE_UNITS_KEY);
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

    private UnitResponseDto mapToResponseDto(Unit unit) {
        UnitResponseDto dto = new UnitResponseDto();
        dto.setId(unit.getId());
        dto.setNumberOfRooms(unit.getNumberOfRooms());
        dto.setType(unit.getType().name());
        dto.setFloor(unit.getFloor());
        dto.setDescription(unit.getDescription());
        dto.setCost(unit.getCost());
        dto.setAvailable(isUnitAvailable(unit.getId(), LocalDateTime.now(), LocalDateTime.now()));

        dto.setBooking(unit.getBookings() != null ? unit.getBookings().stream()
                .map(b -> {
                    BookingResponseDto br = new BookingResponseDto();
                    br.setId(b.getId());
                    br.setUserId(b.getUser().getId());
                    br.setUnitId(unit.getId());
                    br.setStartDate(b.getStartDate());
                    br.setEndDate(b.getEndDate());
                    br.setStatus(b.getStatus().name());
                    br.setPaid(b.isPaid());
                    return br;
                }).toList() : Collections.emptyList());

        return dto;
    }

    // Методы для обновления кэша
    public void incrementCache() {
        redisTemplate.opsForValue().increment(AVAILABLE_UNITS_KEY);
    }

    public void decrementCache() {
        redisTemplate.opsForValue().decrement(AVAILABLE_UNITS_KEY);
    }
}
