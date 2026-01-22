package com.example.booking.dto.response;

import com.example.booking.entity.enums.UnitType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UnitResponseDto {

    private UUID id;
    private int numberOfRooms;
    private String type;
    private int floor;
    private String description;
    private BigDecimal cost;
    private boolean available;
    private List<BookingResponseDto> booking;
}
