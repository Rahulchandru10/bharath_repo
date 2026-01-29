package com.example.airline.controller;


import com.example.airline.dto.BookingRequest;
import com.example.airline.model.BoardingPass;
import com.example.airline.model.Booking;
import com.example.airline.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking Management", description = "APIs for managing bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Operation(summary = "Create booking", description = "Book a flight ticket")
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request,
                                           @RequestParam(defaultValue = "customer") String username) {
        try {
            Booking booking = bookingService.createBooking(username, request);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Process payment", description = "Process payment for a booking")
    @PostMapping("/{id}/payment")
    public ResponseEntity<?> processPayment(@PathVariable Long id) {
        try {
            Booking booking = bookingService.processPayment(id);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Cancel booking", description = "Cancel an existing booking")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            bookingService.cancelBooking(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Booking cancelled successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Check-in", description = "Check-in for a flight")
    @PostMapping("/checkin/{bookingReference}")
    public ResponseEntity<?> checkIn(@PathVariable String bookingReference) {
        try {
            Booking booking = bookingService.checkIn(bookingReference);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Get boarding pass", description = "Generate boarding pass")
    @GetMapping("/boarding-pass/{bookingReference}")
    public ResponseEntity<?> getBoardingPass(@PathVariable String bookingReference) {
        try {
            BoardingPass boardingPass = bookingService.generateBoardingPass(bookingReference);
            return ResponseEntity.ok(boardingPass);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Get user bookings", description = "Get all bookings for a user")
    @GetMapping("/my-bookings")
    public ResponseEntity<List<Booking>> getMyBookings(@RequestParam(defaultValue = "customer") String username) {
        return ResponseEntity.ok(bookingService.getUserBookings(username));
    }

    @Operation(summary = "Get all bookings", description = "Get all bookings (admin)")
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }
}