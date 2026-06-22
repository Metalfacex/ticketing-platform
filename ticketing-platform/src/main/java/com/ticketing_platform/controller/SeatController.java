package com.ticketing_platform.controller;

import com.ticketing_platform.dto.BulkSeatRequestDTO;
import com.ticketing_platform.dto.SeatRequestDTO;
import com.ticketing_platform.dto.SeatResponseDTO;
import com.ticketing_platform.enums.SeatType;
import com.ticketing_platform.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/api/events/{eventId}/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService service;

    @GetMapping
    public List<SeatResponseDTO> getAllByEvent(@PathVariable Long eventId) {
        return service.getAllByEvent(eventId);
    }

    @GetMapping("/{id}")
    public SeatResponseDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/recommend")
    public List<SeatResponseDTO> recommend(
            @PathVariable Long eventId,
            @RequestParam SeatType seatType,
            @RequestParam int count,
            @RequestParam(required = false) String section,
            @RequestParam(defaultValue = "false") boolean consecutive) {
        return service.recommendSeats(eventId, seatType, count, section, null, consecutive);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatResponseDTO create(@PathVariable Long eventId,
                                  @Valid @RequestBody SeatRequestDTO request) {
        return service.create(eventId, request);
    }

    @PutMapping("/{id}")
    public SeatResponseDTO update(@PathVariable Long id,
                                  @Valid @RequestBody SeatRequestDTO request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    public List<SeatResponseDTO> createBulk(@PathVariable Long eventId,
                                            @Valid @RequestBody BulkSeatRequestDTO request) {
        return service.createBulk(eventId, request);
    }

    @PostMapping("/auto-generate")
    public ResponseEntity<List<SeatResponseDTO>> autoGenerate(@PathVariable Long eventId) {
        return ResponseEntity.ok(service.autoGenerateSeats(eventId));
    }
}