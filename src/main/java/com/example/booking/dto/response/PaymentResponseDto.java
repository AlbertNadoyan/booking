package com.example.booking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponseDto {

    private UUID id;
    private UUID bookingID;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}
