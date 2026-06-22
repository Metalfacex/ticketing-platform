package com.ticketing_platform.dto;

import com.ticketing_platform.enums.SeatStatus;
import com.ticketing_platform.enums.SeatType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatResponseDTO {
    private Long id;
    private String seatNumber;
    private String row;
    private String section;
    private SeatType seatType;
    private SeatStatus status;
    private Double price;
    private Long eventId;      // just the id, not the whole event
    private String eventName;  // just the name for convenience
}