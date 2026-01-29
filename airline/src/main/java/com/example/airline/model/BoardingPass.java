package com.example.airline.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoardingPass {
    private String bookingReference;
    private String passengerName;
    private String flightNumber;
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private String seatNumber;
    private String gate;
    private LocalDateTime boardingTime;
}