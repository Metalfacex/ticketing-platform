package com.ticketing_platform.service;

import com.ticketing_platform.dto.BulkSeatRequestDTO;
import com.ticketing_platform.dto.SeatRequestDTO;
import com.ticketing_platform.dto.SeatResponseDTO;
import com.ticketing_platform.entity.Event;
import com.ticketing_platform.entity.Seat;
import com.ticketing_platform.enums.EventType;
import com.ticketing_platform.enums.SeatStatus;
import com.ticketing_platform.enums.SeatType;
import com.ticketing_platform.repository.EventRepository;
import com.ticketing_platform.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;

    private SeatResponseDTO toDTO(Seat seat) {
        return new SeatResponseDTO(
                seat.getId(),
                seat.getSeatNumber(),
                seat.getRow(),
                seat.getSection(),
                seat.getSeatType(),
                seat.getStatus(),
                seat.getPrice(),
                seat.getEvent().getId(),
                seat.getEvent().getName()
        );
    }

    public List<SeatResponseDTO> getAllByEvent(Long eventId) {
        return seatRepository.findByEventId(eventId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public SeatResponseDTO getById(Long id) {
        return toDTO(seatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat not found with id: " + id)));
    }

    public SeatResponseDTO create(Long eventId, SeatRequestDTO request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));

        if (event.getEventType() == EventType.ROCK_CONCERT) {
            throw new RuntimeException("Rock concerts don't have seats!");
        }

        long currentSeatCount = seatRepository.findByEventId(eventId).size();
        if (currentSeatCount >= event.getTotalSeats()) {
            throw new RuntimeException("Cannot add more seats! Event capacity is "
                    + event.getTotalSeats() + " and all seats are already created.");
        }

        Seat seat = new Seat();
        seat.setSeatNumber(request.getSeatNumber());
        seat.setRow(request.getRow());
        seat.setSection(request.getSection());
        seat.setSeatType(request.getSeatType());
        seat.setPrice(request.getPrice());
        seat.setEvent(event);
        seat.setStatus(SeatStatus.AVAILABLE);

        return toDTO(seatRepository.save(seat));
    }

    public SeatResponseDTO update(Long id, SeatRequestDTO request) {
        Seat existing = seatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Seat not found with id: " + id));
        existing.setSeatNumber(request.getSeatNumber());
        existing.setRow(request.getRow());
        existing.setSection(request.getSection());
        existing.setSeatType(request.getSeatType());
        existing.setPrice(request.getPrice());
        return toDTO(seatRepository.save(existing));
    }

    public void delete(Long id) {
        seatRepository.deleteById(id);
    }

    public List<SeatResponseDTO> createBulk(Long eventId, BulkSeatRequestDTO request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + eventId));

        if (event.getEventType() == EventType.ROCK_CONCERT) {
            throw new RuntimeException("Rock concerts don't have seats!");
        }

        long currentSeatCount = seatRepository.findByEventId(eventId).size();
        int newSeatsCount = request.getRows() * request.getSeatsPerRow();

        if (currentSeatCount + newSeatsCount > event.getTotalSeats()) {
            throw new RuntimeException("Cannot add " + newSeatsCount + " seats! "
                    + "Current: " + currentSeatCount
                    + ", Capacity: " + event.getTotalSeats()
                    + ", Available slots: " + (event.getTotalSeats() - currentSeatCount));
        }

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.getRows(); r++) {
            String row = String.valueOf((char) (request.getRowPrefix().charAt(0) + r));
            for (int s = 1; s <= request.getSeatsPerRow(); s++) {
                Seat seat = new Seat();
                seat.setRow(row);
                seat.setSeatNumber(String.valueOf(s));
                seat.setSection(request.getSection());
                seat.setSeatType(request.getSeatType());
                seat.setPrice(request.getPrice());
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setEvent(event);
                seats.add(seat);
            }
        }

        return seatRepository.saveAll(seats)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<SeatResponseDTO> recommendSeats(
            Long eventId, SeatType seatType, int count,
            String section, Double maxBudget, boolean consecutive) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        List<Seat> available;
        if (section != null && !section.isEmpty()) {
            available = seatRepository
                    .findByEventIdAndStatusAndSeatTypeAndSection(
                            eventId, SeatStatus.AVAILABLE, seatType, section);
        } else {
            available = seatRepository
                    .findByEventIdAndStatusAndSeatType(
                            eventId, SeatStatus.AVAILABLE, seatType);
        }

        if (maxBudget != null) {
            available = available.stream()
                    .filter(s -> s.getPrice() <= maxBudget)
                    .toList();
        }

        if (available.isEmpty()) {
            throw new RuntimeException("No available seats matching your criteria!");
        }

        if (available.size() < count) {
            throw new RuntimeException("Not enough available seats. Only "
                    + available.size() + " found.");
        }

        if (event.getEventType() == EventType.STADIUM) {
            return recommendStadiumSeats(available, count);
        } else if (event.getEventType() == EventType.MOVIE_THEATER) {
            List<Seat> sorted = sortByTheaterCenter(available);
            List<Seat> result = findConsecutiveSeats(sorted, count);
            if (!result.isEmpty()) return result.stream().map(this::toDTO).toList();
            return findCenterSeats(sorted, count).stream().map(this::toDTO).toList();
        } else {
            return available.stream().limit(count).map(this::toDTO).toList();
        }
    }

    // ============================================================
    // 🏟️ STADIUM RECOMMENDATION
    // ============================================================

    private List<SeatResponseDTO> recommendStadiumSeats(List<Seat> available, int count) {
        Map<String, Integer> sectionRank = getStadiumSectionRanks();
        Set<String> topSections = Set.of("22", "23", "24", "25");

        // Get all unique sections sorted by rank
        List<String> rankedSections = available.stream()
                .map(Seat::getSection)
                .filter(s -> s != null)
                .distinct()
                .sorted((a, b) -> {
                    int rankA = sectionRank.getOrDefault(a, 99);
                    int rankB = sectionRank.getOrDefault(b, 99);
                    return Integer.compare(rankA, rankB);
                })
                .toList();

        // Try each section in rank order
        for (String sec : rankedSections) {
            List<Seat> sectionSeats = available.stream()
                    .filter(s -> sec.equals(s.getSection()))
                    .toList();

            // Sort rows by proximity to pitch
            List<String> rows = sectionSeats.stream()
                    .map(Seat::getRow)
                    .distinct()
                    .sorted((a, b) -> topSections.contains(sec)
                            ? b.compareTo(a)  // top sections: C closest to pitch
                            : a.compareTo(b)) // others: A closest to pitch
                    .toList();

            // Try each row in order
            for (String row : rows) {
                List<Seat> rowSeats = sectionSeats.stream()
                        .filter(s -> row.equals(s.getRow()))
                        .sorted(Comparator.comparingInt(s -> {
                            try { return Integer.parseInt(s.getSeatNumber()); }
                            catch (Exception e) { return 0; }
                        }))
                        .toList();

                if (rowSeats.size() < count) continue;

                // Find center consecutive window
                int totalSeats = rowSeats.stream()
                        .mapToInt(s -> {
                            try { return Integer.parseInt(s.getSeatNumber()); }
                            catch (Exception e) { return 0; }
                        })
                        .max().orElse(1);

                double centerSeat = totalSeats / 2.0;
                List<Seat> bestWindow = null;
                double bestScore = Double.MAX_VALUE;

                for (int i = 0; i <= rowSeats.size() - count; i++) {
                    List<Seat> window = rowSeats.subList(i, i + count);
                    boolean isConsecutive = true;
                    for (int j = 1; j < window.size(); j++) {
                        int prev = Integer.parseInt(window.get(j-1).getSeatNumber());
                        int curr = Integer.parseInt(window.get(j).getSeatNumber());
                        if (curr - prev != 1) { isConsecutive = false; break; }
                    }
                    if (isConsecutive) {
                        double windowCenter = window.stream()
                                .mapToInt(s -> Integer.parseInt(s.getSeatNumber()))
                                .average().orElse(0);
                        double score = Math.abs(windowCenter - centerSeat);
                        if (score < bestScore) {
                            bestScore = score;
                            bestWindow = new ArrayList<>(window);
                        }
                    }
                }

                if (bestWindow != null) {
                    return bestWindow.stream().map(this::toDTO).toList();
                }
            }
        }

        // Fallback
        return available.stream().limit(count).map(this::toDTO).toList();
    }

    private Map<String, Integer> getStadiumSectionRanks() {
        Map<String, Integer> sectionRank = new HashMap<>();

        // VIP — center bottom, absolute closest
        sectionRank.put("8", 1);
        sectionRank.put("9", 1);

        // Regular — bottom closest row
        sectionRank.put("6", 2);
        sectionRank.put("7", 2);

        // Regular — side inner
        sectionRank.put("15", 3);
        sectionRank.put("16", 3);
        sectionRank.put("2", 3);
        sectionRank.put("3", 3);

        // Economy — top (only 1 row of sections, directly at pitch edge)
        sectionRank.put("22", 4);
        sectionRank.put("23", 4);
        sectionRank.put("24", 4);
        sectionRank.put("25", 4);

        // Economy — bottom 2nd row
        sectionRank.put("10", 5);
        sectionRank.put("11", 5);

        // Economy — side outer
        sectionRank.put("14", 6);
        sectionRank.put("17", 6);
        sectionRank.put("1", 6);
        sectionRank.put("4", 6);

        return sectionRank;
    }

    // ============================================================
    // 🎬 THEATER RECOMMENDATION
    // ============================================================

    private List<Seat> sortByTheaterCenter(List<Seat> seats) {
        int totalRows = seats.stream()
                .map(s -> (int)(s.getRow().charAt(0) - 'A' + 1))
                .distinct()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(1);

        int totalSeatsPerRow = seats.stream()
                .mapToInt(s -> {
                    try { return Integer.parseInt(s.getSeatNumber()); }
                    catch (Exception e) { return 0; }
                })
                .max()
                .orElse(1);

        double centerSeat = totalSeatsPerRow / 2.0;

        return seats.stream()
                .sorted((a, b) -> {
                    double scoreA = getTheaterScoreByType(a, totalRows, centerSeat);
                    double scoreB = getTheaterScoreByType(b, totalRows, centerSeat);
                    return Double.compare(scoreA, scoreB);
                })
                .toList();
    }

    private double getTheaterScoreByType(Seat seat, int totalRows, double centerSeat) {
        double rowNum = seat.getRow().charAt(0) - 'A' + 1;
        double seatNum;
        try { seatNum = Double.parseDouble(seat.getSeatNumber()); }
        catch (Exception e) { seatNum = centerSeat; }

        double horizontalDistance = Math.abs(seatNum - centerSeat);

        double idealRow;
        switch (seat.getSeatType()) {
            case VIP:
                idealRow = 1.5;
                break;
            case REGULAR:
                idealRow = totalRows * 0.5;
                break;
            case ECONOMY:
                idealRow = totalRows * 0.4;
                break;
            case ACCESSIBILITY:
                idealRow = 1.0;
                break;
            default:
                idealRow = totalRows * 0.5;
        }

        double verticalDistance = Math.abs(rowNum - idealRow);
        return (horizontalDistance * 1.5) + verticalDistance;
    }

    // ============================================================
    // 🔧 SHARED HELPERS
    // ============================================================

    private List<Seat> findConsecutiveSeats(List<Seat> seats, int count) {
        LinkedHashMap<String, List<Seat>> byRow = new LinkedHashMap<>();
        for (Seat seat : seats) {
            String key = (seat.getSection() != null ? seat.getSection() : "")
                    + "-" + seat.getRow();
            byRow.computeIfAbsent(key, k -> new ArrayList<>()).add(seat);
        }

        for (List<Seat> rowSeats : byRow.values()) {
            if (rowSeats.size() < count) continue;

            List<Seat> sorted = rowSeats.stream()
                    .sorted(Comparator.comparingInt(s -> {
                        try { return Integer.parseInt(s.getSeatNumber()); }
                        catch (Exception e) { return 0; }
                    }))
                    .toList();

            int totalSeats = sorted.stream()
                    .mapToInt(s -> {
                        try { return Integer.parseInt(s.getSeatNumber()); }
                        catch (Exception e) { return 0; }
                    })
                    .max().orElse(1);

            double centerSeat = totalSeats / 2.0;
            List<Seat> bestWindow = null;
            double bestScore = Double.MAX_VALUE;

            for (int i = 0; i <= sorted.size() - count; i++) {
                List<Seat> window = sorted.subList(i, i + count);
                boolean isConsecutive = true;
                for (int j = 1; j < window.size(); j++) {
                    int prev = Integer.parseInt(window.get(j-1).getSeatNumber());
                    int curr = Integer.parseInt(window.get(j).getSeatNumber());
                    if (curr - prev != 1) { isConsecutive = false; break; }
                }
                if (isConsecutive) {
                    double windowCenter = window.stream()
                            .mapToInt(s -> Integer.parseInt(s.getSeatNumber()))
                            .average().orElse(0);
                    double score = Math.abs(windowCenter - centerSeat);
                    if (score < bestScore) {
                        bestScore = score;
                        bestWindow = new ArrayList<>(window);
                    }
                }
            }

            if (bestWindow != null) return bestWindow;
        }

        return new ArrayList<>();
    }

    private List<Seat> findCenterSeats(List<Seat> sorted, int count) {
        if (sorted.size() <= count) return new ArrayList<>(sorted);

        Map<String, List<Seat>> byRow = new LinkedHashMap<>();
        for (Seat seat : sorted) {
            String key = (seat.getSection() != null ? seat.getSection() : "")
                    + "-" + seat.getRow();
            byRow.computeIfAbsent(key, k -> new ArrayList<>()).add(seat);
        }

        for (List<Seat> rowSeats : byRow.values()) {
            if (rowSeats.size() < count) continue;

            List<Seat> rowSorted = rowSeats.stream()
                    .sorted(Comparator.comparingInt(s -> {
                        try { return Integer.parseInt(s.getSeatNumber()); }
                        catch (Exception e) { return 0; }
                    }))
                    .toList();

            int totalSeatsInRow = rowSorted.stream()
                    .mapToInt(s -> {
                        try { return Integer.parseInt(s.getSeatNumber()); }
                        catch (Exception e) { return 0; }
                    })
                    .max().orElse(1);

            double centerSeat = totalSeatsInRow / 2.0;

            return rowSorted.stream()
                    .sorted(Comparator.comparingDouble(s -> {
                        try {
                            return Math.abs(Integer.parseInt(s.getSeatNumber()) - centerSeat);
                        } catch (Exception e) { return 99.0; }
                    }))
                    .limit(count)
                    .toList();
        }

        return sorted.stream().limit(count).toList();
    }


    public List<SeatResponseDTO> autoGenerateSeats(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (event.getEventType() == EventType.ROCK_CONCERT) {
            throw new RuntimeException("Rock concerts don't need seats!");
        }

        // Clear existing seats first
        List<Seat> existing = seatRepository.findByEventId(eventId);
        seatRepository.deleteAll(existing);

        List<Seat> seats = new ArrayList<>();

        if (event.getEventType() == EventType.MOVIE_THEATER) {
            seats = autoGenerateTheaterSeats(event);
        } else if (event.getEventType() == EventType.STADIUM) {
            seats = autoGenerateStadiumSeats(event);
        }

        List<Seat> saved = seatRepository.saveAll(seats);

        // Update available seats count
        event.setAvailableSeats(saved.size());
        event.setTotalSeats(saved.size());
        eventRepository.save(event);

        return saved.stream().map(this::toDTO).toList();
    }

    private List<Seat> autoGenerateTheaterSeats(Event event) {
        List<Seat> seats = new ArrayList<>();
        int total = event.getTotalSeats();

        // Calculate dimensions
        int seatsPerRow = (int) Math.ceil(Math.sqrt(total * 1.5));
        int totalRows = (int) Math.ceil((double) total / seatsPerRow);

        // Make sure we don't exceed total
        // Adjust seatsPerRow if needed
        while (totalRows * seatsPerRow > total + seatsPerRow) {
            seatsPerRow--;
            totalRows = (int) Math.ceil((double) total / seatsPerRow);
        }

        int centerSeat = seatsPerRow / 2;
        int vipZoneStart = centerSeat - seatsPerRow / 6;
        int vipZoneEnd = centerSeat + seatsPerRow / 6;
        int edgeSize = Math.max(1, seatsPerRow / 7);

        for (int r = 0; r < totalRows; r++) {
            String row = String.valueOf((char) ('A' + r));
            boolean isBackRow = r >= totalRows * 0.7;
            boolean isFrontRow = r == 0;

            for (int s = 1; s <= seatsPerRow; s++) {
                boolean isEdge = s <= edgeSize || s > seatsPerRow - edgeSize;
                boolean isVipCenter = s >= vipZoneStart && s <= vipZoneEnd;

                SeatType type;
                double price;

                if (isFrontRow && isVipCenter) {
                    type = SeatType.VIP;
                    price = 50.00;
                } else if (isFrontRow && s > vipZoneEnd && s <= vipZoneEnd + 2) {
                    type = SeatType.ACCESSIBILITY;
                    price = 15.00;
                } else if (isBackRow || isEdge) {
                    type = SeatType.ECONOMY;
                    price = 10.00;
                } else {
                    type = SeatType.REGULAR;
                    price = 25.00;
                }

                seats.add(createSeat(String.valueOf(s), row, null, type, price, event));
            }
        }

        return seats;
    }

    private List<Seat> autoGenerateStadiumSeats(Event event) {
        List<Seat> seats = new ArrayList<>();
        int total = event.getTotalSeats();

        // Distribute seats across sections
        // Layout: 20 sections total
        // VIP: 2 sections (8,9) — 10% of total
        // Regular bottom: 2 sections (6,7) — 15% of total
        // Regular sides: 4 sections (2,3,15,16) — 20% of total
        // Economy top: 4 sections (22,23,24,25) — 20% of total
        // Economy bottom: 2 sections (10,11) — 15% of total
        // Economy sides: 4 sections (1,4,14,17) — 20% of total

        int vipPerSection = Math.max(10, (int)(total * 0.10 / 2));
        int regularBottomPerSection = Math.max(10, (int)(total * 0.15 / 2));
        int regularSidePerSection = Math.max(8, (int)(total * 0.20 / 4));
        int economyTopPerSection = Math.max(8, (int)(total * 0.20 / 4));
        int economyBottomPerSection = Math.max(8, (int)(total * 0.15 / 2));
        int economySidePerSection = Math.max(8, (int)(total * 0.20 / 4));

        // Calculate rows and seats per row for each type
        int vipRows = 3;
        int vipSeatsPerRow = (int) Math.ceil((double) vipPerSection / vipRows);

        int regBotRows = 3;
        int regBotSeatsPerRow = (int) Math.ceil((double) regularBottomPerSection / regBotRows);

        int regSideRows = 3;
        int regSideSeatsPerRow = (int) Math.ceil((double) regularSidePerSection / regSideRows);

        int ecoTopRows = 3;
        int ecoTopSeatsPerRow = (int) Math.ceil((double) economyTopPerSection / ecoTopRows);

        int ecoBotRows = 3;
        int ecoBotSeatsPerRow = (int) Math.ceil((double) economyBottomPerSection / ecoBotRows);

        int ecoSideRows = 3;
        int ecoSideSeatsPerRow = (int) Math.ceil((double) economySidePerSection / ecoSideRows);

        String[] rows3 = {"A", "B", "C"};

        // VIP sections 8, 9
        for (String section : new String[]{"8", "9"}) {
            for (String row : rows3) {
                for (int i = 1; i <= vipSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.VIP, 150.00, event));
                }
            }
        }

        // Regular bottom sections 6, 7
        for (String section : new String[]{"6", "7"}) {
            for (String row : rows3) {
                for (int i = 1; i <= regBotSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.REGULAR, 80.00, event));
                }
            }
        }

        // Regular side sections 2, 3, 15, 16
        for (String section : new String[]{"2", "3", "15", "16"}) {
            for (String row : rows3) {
                for (int i = 1; i <= regSideSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.REGULAR, 70.00, event));
                }
            }
        }

        // Economy top sections 22, 23, 24, 25
        for (String section : new String[]{"22", "23", "24", "25"}) {
            for (String row : rows3) {
                for (int i = 1; i <= ecoTopSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.ECONOMY, 30.00, event));
                }
            }
        }

        // Economy bottom sections 10, 11
        for (String section : new String[]{"10", "11"}) {
            for (String row : rows3) {
                for (int i = 1; i <= ecoBotSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.ECONOMY, 40.00, event));
                }
            }
        }

        // Economy side sections 1, 4, 14, 17
        for (String section : new String[]{"1", "4", "14", "17"}) {
            for (String row : rows3) {
                for (int i = 1; i <= ecoSideSeatsPerRow; i++) {
                    seats.add(createSeat(String.valueOf(i), row, section,
                            SeatType.ECONOMY, 40.00, event));
                }
            }
        }

        return seats;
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
