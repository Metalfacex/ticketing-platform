package com.ticketing_platform.dto;

import com.ticketing_platform.enums.SeatType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BulkSeatRequestDTO {

    @NotNull(message = "Number of rows is required")
    @Min(value = 1, message = "Must have at least 1 row")
    private int rows;

    @NotNull(message = "Seats per row is required")
    @Min(value = 1, message = "Must have at least 1 seat per row")
    private int seatsPerRow;

    private String section;

    @NotNull(message = "Seat type is required")
    private SeatType seatType;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    private Double price;

    @NotBlank(message = "Row prefix is required")
    private String rowPrefix;
}