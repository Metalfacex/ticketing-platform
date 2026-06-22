package com.ticketing_platform.service;

import com.ticketing_platform.dto.TicketResponseDTO;
import com.ticketing_platform.entity.Event;
import com.ticketing_platform.entity.Seat;
import com.ticketing_platform.entity.Ticket;
import com.ticketing_platform.entity.User;
import com.ticketing_platform.enums.EventType;
import com.ticketing_platform.enums.SeatStatus;
import com.ticketing_platform.enums.TicketStatus;
import com.ticketing_platform.repository.EventRepository;
import com.ticketing_platform.repository.SeatRepository;
import com.ticketing_platform.repository.TicketRepository;
import com.ticketing_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;


    private TicketResponseDTO toDTO(Ticket ticket) {
        TicketResponseDTO dto = new TicketResponseDTO();
        dto.setId(ticket.getId());
        dto.setStatus(ticket.getStatus());
        dto.setPurchaseDate(ticket.getPurchaseDate());
        dto.setUserId(ticket.getUser().getId());
        dto.setUserName(ticket.getUser().getName());
        dto.setEventId(ticket.getEvent().getId());
        dto.setEventName(ticket.getEvent().getName());
        if (ticket.getSeat() != null) {
            dto.setSeatId(ticket.getSeat().getId());
            dto.setSeatNumber(ticket.getSeat().getSeatNumber());
            dto.setRow(ticket.getSeat().getRow());
        }
        // Generate unique QR string
        dto.setQrCode(
                "TicketingGE\n" +
                        "Ticket #" + ticket.getId() + "\n" +
                        "Event: " + ticket.getEvent().getName() + "\n" +
                        "User: " + ticket.getUser().getName() + "\n" +
                        (ticket.getSeat() != null ?
                                "Seat: Row " + ticket.getSeat().getRow() +
                                        ", No." + ticket.getSeat().getSeatNumber() + "\n" : "General Admission\n") +
                        "Status: " + ticket.getStatus() + "\n" +
                        "Date: " + ticket.getPurchaseDate()
        );
        return dto;
    }

    public List<TicketResponseDTO> getAll() {
        return ticketRepository.findAll().stream().map(this::toDTO).toList();
    }

    public TicketResponseDTO getById(Long id) {
        return toDTO(ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id)));
    }

    public List<TicketResponseDTO> getByUser(Long userId) {
        return ticketRepository.findByUserId(userId).stream().map(this::toDTO).toList();
    }
    @Transactional
    public TicketResponseDTO purchase(Long userId, Long eventId, Long seatId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found: " + eventId));
        if (event.getAvailableSeats() <= 0) {
            throw new RuntimeException("No available seats for this event!");
        }
        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setEvent(event);
        ticket.setStatus(TicketStatus.ACTIVE);
        ticket.setPurchaseDate(LocalDateTime.now());
        if (event.getEventType() != EventType.ROCK_CONCERT) {
            if (seatId == null) {
                throw new RuntimeException("Seat is required for this event type!");
            }
            Seat seat = seatRepository.findById(seatId)
                    .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));
            if (!seat.getEvent().getId().equals(eventId)) {
                throw new RuntimeException("Seat does not belong to this event!");
            }
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new RuntimeException("Seat is not available!");
            }
            seat.setStatus(SeatStatus.SOLD);
            seatRepository.save(seat);
            ticket.setSeat(seat);
        }
        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        return toDTO(ticketRepository.save(ticket));
    }

    public TicketResponseDTO cancel(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + id));

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new RuntimeException("Ticket is already cancelled!");
        }

        // Free up the seat if there was one
        if (ticket.getSeat() != null) {
            Seat seat = ticket.getSeat();
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }

        // Restore available seats on event
        Event event = ticket.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + 1);
        eventRepository.save(event);

        ticket.setStatus(TicketStatus.CANCELLED);
        return toDTO(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponseDTO reserve(Long userId, Long eventId, Long seatId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found: " + eventId));

        if (event.getEventType() == EventType.ROCK_CONCERT) {
            throw new RuntimeException("Rock concerts don't have reserved seats!");
        }

        if (seatId == null) {
            throw new RuntimeException("Seat is required for reservation!");
        }

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found: " + seatId));

        if (!seat.getEvent().getId().equals(eventId)) {
            throw new RuntimeException("Seat does not belong to this event!");
        }

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new RuntimeException("Seat is not available for reservation!");
        }

        // Mark seat as RESERVED
        seat.setStatus(SeatStatus.RESERVED);
        seatRepository.save(seat);

        // Reduce available seats
        event.setAvailableSeats(event.getAvailableSeats() - 1);
        eventRepository.save(event);

        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setEvent(event);
        ticket.setSeat(seat);
        ticket.setStatus(TicketStatus.RESERVED);
        ticket.setPurchaseDate(LocalDateTime.now());

        return toDTO(ticketRepository.save(ticket));
    }

    public TicketResponseDTO confirmReservation(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found: " + ticketId));

        if (ticket.getStatus() != TicketStatus.RESERVED) {
            throw new RuntimeException("Ticket is not in RESERVED status!");
        }

        // Mark seat as SOLD
        Seat seat = ticket.getSeat();
        seat.setStatus(SeatStatus.SOLD);
        seatRepository.save(seat);

        ticket.setStatus(TicketStatus.ACTIVE);
        return toDTO(ticketRepository.save(ticket));
    }
}