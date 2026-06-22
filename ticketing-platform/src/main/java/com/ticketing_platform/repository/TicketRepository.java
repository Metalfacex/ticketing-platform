package com.ticketing_platform.repository;

import com.ticketing_platform.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // All tickets for a user
    List<Ticket> findByUserId(Long userId);

    // All tickets for an event
    List<Ticket> findByEventId(Long eventId);

    // Check if seat is already taken
    boolean existsBySeatIdAndStatusNot(Long seatId, com.ticketing_platform.enums.TicketStatus status);
}