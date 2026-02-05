package com.example.booking.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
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
public class BookingRequestDto {

    @NotNull(message = "User ID must be specified")
    private UUID userId;

    @NotNull(message = "Unit ID must be specified")
    private UUID unitId;

    @NotNull(message = "Start date must be specified")
    @Future(message = "Start date must be in the future")
    private LocalDateTime startDate;

    @NotNull(message = "End date must be specified")
    @Future(message = "End date must be in the future")
    private LocalDateTime endDate;
}
