package com.ticketing_platform.repository;

import com.ticketing_platform.entity.Event;
import com.ticketing_platform.enums.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Filter by event type
    List<Event> findByEventType(EventType eventType);

    // Filter by location
    List<Event> findByLocationContainingIgnoreCase(String location);

    // Search by name
    List<Event> findByNameContainingIgnoreCase(String name);

    // Filter by available seats
    List<Event> findByAvailableSeatsGreaterThan(int seats);

    // Combined search - name OR location + optional event type
    @Query(value = "SELECT * FROM events WHERE " +
            "(:name IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:location IS NULL OR LOWER(location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
            "(:eventType IS NULL OR event_type = :eventType) AND " +
            "(:onlyAvailable = false OR available_seats > 0) AND " +
            "(:dateFrom IS NULL OR date >= CAST(:dateFrom AS timestamp)) AND " +
            "(:dateTo IS NULL OR date <= CAST(:dateTo AS timestamp))",
            nativeQuery = true)
    List<Event> search(
            @Param("name") String name,
            @Param("location") String location,
            @Param("eventType") String eventType,
            @Param("onlyAvailable") boolean onlyAvailable,
            @Param("dateFrom") String dateFrom,
            @Param("dateTo") String dateTo
    );
}