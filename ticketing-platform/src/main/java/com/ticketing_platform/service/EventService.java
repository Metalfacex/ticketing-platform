package com.ticketing_platform.service;

import com.ticketing_platform.entity.Event;
import com.ticketing_platform.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ticketing_platform.enums.EventType;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository repository;

    public List<Event> getAll() {
        return repository.findAll();
    }

    public Event getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    public Event create(Event event) {
        // When creating an event, available seats = total seats
        event.setAvailableSeats(event.getTotalSeats());
        return repository.save(event);
    }

    public Event update(Long id, Event updated) {
        Event existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setDate(updated.getDate());
        existing.setLocation(updated.getLocation());
        existing.setPrice(updated.getPrice());
        existing.setTotalSeats(updated.getTotalSeats());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<Event> search(String name, String location, EventType eventType,
                              boolean onlyAvailable, String dateFrom, String dateTo) {
        return repository.search(
                name,
                location,
                eventType != null ? eventType.name() : null,
                onlyAvailable,
                dateFrom,
                dateTo
        );
    }
}