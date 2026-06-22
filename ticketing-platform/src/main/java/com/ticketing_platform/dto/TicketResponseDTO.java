package com.ticketing_platform.dto;

import com.ticketing_platform.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponseDTO {
    private Long id;
    private TicketStatus status;
    private LocalDateTime purchaseDate;
    // User info
    private Long userId;
    private String userName;
    // Event info
    private Long eventId;
    private String eventName;
    // Seat info (nullable for rock concerts)
    private Long seatId;
    private String seatNumber;
    private String row;

    private String qrCode;
}