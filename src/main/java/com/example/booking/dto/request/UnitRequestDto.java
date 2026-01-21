package com.example.booking.dto.request;

import com.example.booking.entity.enums.UnitType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UnitRequestDto {

    @Min(value = 1, message = "Nuber of rooms must be at least 1")
    private int numberOfRooms;

    @NotNull(message = "Type must be specified")
    private String type;

    @Min(value = 0, message = "Floor cannot be negative")
    private int floor;

    @NotBlank(message = "Description cannot be empty")
    @Size(max = 1000, message = "Description too long")
    private String description;

    @NotNull(message = "Cost must be specified")
    @DecimalMin(value = "0.0", inclusive = false, message = "Cost must be positive")
    private BigDecimal cost;
}
