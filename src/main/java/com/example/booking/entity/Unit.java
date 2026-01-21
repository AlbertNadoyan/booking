package com.example.booking.entity;

import com.example.booking.entity.enums.UnitType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "units")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private int numberOfRooms;

    @Enumerated(EnumType.STRING)
    private UnitType type;

    private int floor;

    private String description;

    private BigDecimal cost;

    @OneToMany(mappedBy = "unit", cascade = CascadeType.ALL)
    private List<Booking> bookings;
}
