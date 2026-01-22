package com.example.booking.entity;

import jakarta.persistence.*;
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
@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    private String entityType;
    private UUID entityId;
    private String eventType;

    @Column(updatable = false)
    private LocalDateTime createdAt;
    private String description;

    @PrePersist
    protected void onCreate(){
        createdAt = LocalDateTime.now();
    }
}
