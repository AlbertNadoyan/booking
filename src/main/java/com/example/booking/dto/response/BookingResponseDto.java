package com.example.booking.dto.response;

import com.example.booking.entity.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponseDto {

    private UUID id;
    private UUID userId;
    private UUID unitId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private boolean paid;
}
