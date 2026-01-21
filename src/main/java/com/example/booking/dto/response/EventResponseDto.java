package com.example.booking.dto.response;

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
public class EventResponseDto {

    private UUID id;
    private String entityType;
    private UUID entityId;
    private String eventType;
    private LocalDateTime createdAt;
    private String description;
}
