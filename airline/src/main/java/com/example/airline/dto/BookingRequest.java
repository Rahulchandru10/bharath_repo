package com.example.airline.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    private Long flightId;
    private List<PassengerDTO> passengers;

    @Data
    public static class PassengerDTO {
        private String firstName;
        private String lastName;
        private Integer age;
        private String gender;
        private String seatNumber;
        private String passportNumber;
    }
}