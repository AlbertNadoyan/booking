package com.example.booking.repository;

import com.example.booking.entity.Booking;
import com.example.booking.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByUnitIdAndStatusIn(UUID unitId, List<BookingStatus> statuses);
}
