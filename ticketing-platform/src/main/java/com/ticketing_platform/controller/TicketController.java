package com.ticketing_platform.controller;

import com.ticketing_platform.dto.TicketResponseDTO;
import com.ticketing_platform.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService service;

    @GetMapping
    public List<TicketResponseDTO> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public TicketResponseDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/user/{userId}")
    public List<TicketResponseDTO> getByUser(@PathVariable Long userId) {
        return service.getByUser(userId);
    }

    @PostMapping("/purchase")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponseDTO purchase(
            @RequestParam Long userId,
            @RequestParam Long eventId,
            @RequestParam(required = false) Long seatId) {
        return service.purchase(userId, eventId, seatId);
    }

    @PutMapping("/{id}/cancel")
    public TicketResponseDTO cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    // User reserves a seat
    @PostMapping("/reserve")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponseDTO reserve(
            @RequestParam Long userId,
            @RequestParam Long eventId,
            @RequestParam Long seatId) {
        return service.reserve(userId, eventId, seatId);
    }

    // User confirms and pays for reservation
    @PutMapping("/{id}/confirm")
    public TicketResponseDTO confirm(@PathVariable Long id) {
        return service.confirmReservation(id);
    }
}