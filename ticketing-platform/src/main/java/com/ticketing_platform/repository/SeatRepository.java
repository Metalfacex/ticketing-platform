package com.ticketing_platform.repository;

import com.ticketing_platform.entity.Seat;
import com.ticketing_platform.enums.SeatStatus;
import com.ticketing_platform.enums.SeatType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByEventId(Long eventId);

    List<Seat> findByEventIdAndStatus(Long eventId, SeatStatus status);

    List<Seat> findByEventIdAndStatusAndSeatType(Long eventId, SeatStatus status, SeatType seatType);

    List<Seat> findByEventIdAndStatusAndSeatTypeAndSection(
            Long eventId, SeatStatus status, SeatType seatType, String section);
}