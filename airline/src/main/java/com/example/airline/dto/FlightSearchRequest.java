package com.example.airline.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class FlightSearchRequest {
    private String source;
    private String destination;
    private LocalDate travelDate;
}