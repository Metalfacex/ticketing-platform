package com.ticketing_platform.config;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.ticketing_platform.entity.Event;
import com.ticketing_platform.entity.Seat;
import com.ticketing_platform.entity.User;
import com.ticketing_platform.enums.EventType;
import com.ticketing_platform.enums.SeatStatus;
import com.ticketing_platform.enums.SeatType;
import com.ticketing_platform.enums.UserRole;
import com.ticketing_platform.repository.EventRepository;
import com.ticketing_platform.repository.SeatRepository;
import com.ticketing_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Override
    public void run(String... args) {
        seedUsers();
        seedEvents();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        String hashed = BCrypt.withDefaults()
                .hashToString(12, "password123".toCharArray());

        userRepository.saveAll(List.of(
                createUser("Admin User", "admin@ticketing.com", hashed, UserRole.ADMIN),
                createUser("John Doe", "john@example.com", hashed, UserRole.USER),
                createUser("Jane Smith", "jane@example.com", hashed, UserRole.USER)
        ));
        System.out.println("✅ Users seeded");
    }

    private void seedEvents() {
        if (eventRepository.count() > 0) return;

        // Movie Theater
        Event movie = new Event();
        movie.setName("მაიკლი");
        movie.setDescription("საუკეთესო კონცერტი თბილისში");
        movie.setDate(LocalDateTime.now().plusMonths(2));
        movie.setLocation("კავეა ისთ პოინთი");
        movie.setPrice(10.00);
        movie.setTotalSeats(200);
        movie.setAvailableSeats(200);
        movie.setEventType(EventType.MOVIE_THEATER);
        movie.setVenueLayout("10x18");
        movie.setImageUrl("https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=800");
        eventRepository.save(movie);
        seedMovieSeats(movie);

        // Stadium
        Event stadium = new Event();
        stadium.setName("Champions League Final");
        stadium.setDescription("UEFA Champions League Final 2026");
        stadium.setDate(LocalDateTime.now().plusMonths(2));
        stadium.setLocation("დინამო არენა");
        stadium.setPrice(30.00);
        stadium.setTotalSeats(1500);
        stadium.setAvailableSeats(1500);
        stadium.setEventType(EventType.STADIUM);
        stadium.setImageUrl("https://images.unsplash.com/photo-1459865264687-595d652de67e?w=800");
        eventRepository.save(stadium);
        seedStadiumSeats(stadium);

        // Rock Concert
        Event rock = new Event();
        rock.setName("Rock Fest Tbilisi");
        rock.setDescription("Biggest rock concert of the year");
        rock.setDate(LocalDateTime.now().plusMonths(2));
        rock.setLocation("Tbilisi Arena");
        rock.setPrice(49.99);
        rock.setTotalSeats(500);
        rock.setAvailableSeats(500);
        rock.setEventType(EventType.ROCK_CONCERT);
        rock.setImageUrl("https://images.unsplash.com/photo-1540039155733-5bb30b53aa14?w=800");
        eventRepository.save(rock);

        // Extra Movie
        Event movie2 = new Event();
        movie2.setName("Inception");
        movie2.setDescription("Christopher Nolan masterpiece");
        movie2.setDate(LocalDateTime.now().plusMonths(2));
        movie2.setLocation("კავეა გალერეა");
        movie2.setPrice(15.00);
        movie2.setTotalSeats(150);
        movie2.setAvailableSeats(150);
        movie2.setEventType(EventType.MOVIE_THEATER);
        movie2.setVenueLayout("8x15");
        movie2.setImageUrl("https://images.unsplash.com/photo-1440404653325-ab127d49abc1?w=800");
        eventRepository.save(movie2);
        seedMovieSeats(movie2);

        // Extra Concert
        Event concert2 = new Event();
        concert2.setName("Jazz Night Tbilisi");
        concert2.setDescription("An unforgettable jazz evening in Tbilisi");
        concert2.setDate(LocalDateTime.now().plusMonths(2));
        concert2.setLocation("Fabrika Tbilisi");
        concert2.setPrice(35.00);
        concert2.setTotalSeats(300);
        concert2.setAvailableSeats(300);
        concert2.setEventType(EventType.ROCK_CONCERT);
        concert2.setImageUrl("https://images.unsplash.com/photo-1415201364774-f6f0bb35f28f?w=800");
        eventRepository.save(concert2);

        System.out.println("✅ Events seeded");
    }

    private void seedMovieSeats(Event event) {
        List<Seat> seats = new ArrayList<>();

        // Row A — front row
        seats.add(createSeat("1", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("2", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("3", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("4", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("5", "A", null, SeatType.VIP, 50.00, event));
        seats.add(createSeat("6", "A", null, SeatType.VIP, 50.00, event));
        seats.add(createSeat("7", "A", null, SeatType.VIP, 50.00, event));
        seats.add(createSeat("8", "A", null, SeatType.ACCESSIBILITY, 15.00, event));
        seats.add(createSeat("9", "A", null, SeatType.ACCESSIBILITY, 15.00, event));
        seats.add(createSeat("10", "A", null, SeatType.ACCESSIBILITY, 15.00, event));
        seats.add(createSeat("11", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("12", "A", null, SeatType.ECONOMY, 10.00, event));
        seats.add(createSeat("13", "A", null, SeatType.ECONOMY, 10.00, event));

        // Rows B-E
        for (String row : new String[]{"B", "C", "D", "E"}) {
            seats.add(createSeat("1", row, null, SeatType.ECONOMY, 10.00, event));
            seats.add(createSeat("2", row, null, SeatType.ECONOMY, 10.00, event));
            for (int i = 3; i <= 11; i++) {
                seats.add(createSeat(String.valueOf(i), row, null, SeatType.REGULAR, 25.00, event));
            }
            seats.add(createSeat("12", row, null, SeatType.ECONOMY, 10.00, event));
            seats.add(createSeat("13", row, null, SeatType.ECONOMY, 10.00, event));
        }

        // Rows F-G
        for (String row : new String[]{"F", "G"}) {
            seats.add(createSeat("1", row, null, SeatType.ECONOMY, 10.00, event));
            seats.add(createSeat("2", row, null, SeatType.ECONOMY, 10.00, event));
            for (int i = 3; i <= 11; i++) {
                seats.add(createSeat(String.valueOf(i), row, null, SeatType.REGULAR, 25.00, event));
            }
            seats.add(createSeat("12", row, null, SeatType.ECONOMY, 10.00, event));
            seats.add(createSeat("13", row, null, SeatType.ECONOMY, 10.00, event));
        }

        // Rows H-J
        for (String row : new String[]{"H", "I", "J"}) {
            for (int i = 1; i <= 13; i++) {
                seats.add(createSeat(String.valueOf(i), row, null, SeatType.ECONOMY, 10.00, event));
            }
        }

        seatRepository.saveAll(seats);
        System.out.println("✅ Movie seats seeded: " + seats.size());
    }

    private void seedStadiumSeats(Event event) {
        List<Seat> seats = new ArrayList<>();
        String[] threeRows = {"A", "B", "C"};

        // VIP sections 8 & 9
        for (String section : new String[]{"8", "9"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 15; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.VIP, 150.00, event));
                }
            }
        }

        // Bottom REGULAR sections 6, 7
        for (String section : new String[]{"6", "7"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 15; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.REGULAR, 80.00, event));
                }
            }
        }

        // Bottom ECONOMY sections 10, 11
        for (String section : new String[]{"10", "11"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 15; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.ECONOMY, 40.00, event));
                }
            }
        }

        // Left REGULAR sections 15, 16
        for (String section : new String[]{"15", "16"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 12; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.REGULAR, 70.00, event));
                }
            }
        }

        // Left ECONOMY sections 14, 17
        for (String section : new String[]{"14", "17"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 12; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.ECONOMY, 40.00, event));
                }
            }
        }

        // Right REGULAR sections 2, 3
        for (String section : new String[]{"2", "3"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 12; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.REGULAR, 70.00, event));
                }
            }
        }

        // Right ECONOMY sections 1, 4
        for (String section : new String[]{"1", "4"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 12; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.ECONOMY, 40.00, event));
                }
            }
        }

        // Top ECONOMY sections 22, 23, 24, 25
        for (String section : new String[]{"22", "23", "24", "25"}) {
            for (String row : threeRows) {
                for (int i = 1; i <= 12; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section, SeatType.ECONOMY, 30.00, event));
                }
            }
        }

        seatRepository.saveAll(seats);
        System.out.println("✅ Stadium seats seeded: " + seats.size());
    }

    private User createUser(String name, String email, String password, UserRole role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }

    private Seat createSeat(String seatNumber, String row, String section,
                            SeatType type, Double price, Event event) {
        Seat seat = new Seat();
        seat.setSeatNumber(seatNumber);
        seat.setRow(row);
        seat.setSection(section);
        seat.setSeatType(type);
        seat.setPrice(price);
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setEvent(event);
        return seat;
    }
}