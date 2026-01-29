package com.example.airline.service;

import com.example.airline.dto.BookingRequest;
import com.example.airline.model.*;
import com.example.airline.repository.BookingRepository;
import com.example.airline.repository.FlightRepository;
import com.example.airline.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Booking createBooking(String username, BookingRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Flight flight = flightRepository.findById(request.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        if (flight.getAvailableSeats() < request.getPassengers().size()) {
            throw new RuntimeException("Not enough seats available");
        }

        Booking booking = new Booking();
        booking.setBookingReference(generateBookingReference());
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setBookingDate(LocalDateTime.now());
        booking.setTotalAmount(flight.getPrice() * request.getPassengers().size());
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setPaymentStatus(Booking.PaymentStatus.PENDING);

        for (BookingRequest.PassengerDTO passengerDTO : request.getPassengers()) {
            Passenger passenger = new Passenger();
            passenger.setBooking(booking);
            passenger.setFirstName(passengerDTO.getFirstName());
            passenger.setLastName(passengerDTO.getLastName());
            passenger.setAge(passengerDTO.getAge());
            passenger.setGender(passengerDTO.getGender());
            passenger.setSeatNumber(passengerDTO.getSeatNumber());
            passenger.setPassportNumber(passengerDTO.getPassportNumber());

            booking.getPassengers().add(passenger);
        }

        // Update available seats
        flight.setAvailableSeats(flight.getAvailableSeats() - request.getPassengers().size());
        flightRepository.save(flight);

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking processPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setPaymentStatus(Booking.PaymentStatus.PAID);
        return bookingRepository.save(booking);
    }

    @Transactional
    public void cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking already cancelled");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setPaymentStatus(Booking.PaymentStatus.REFUNDED);

        // Restore available seats
        Flight flight = booking.getFlight();
        flight.setAvailableSeats(flight.getAvailableSeats() + booking.getPassengers().size());
        flightRepository.save(flight);

        bookingRepository.save(booking);
    }

    @Transactional
    public Booking checkIn(String bookingReference) {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (booking.getStatus() != Booking.BookingStatus.CONFIRMED) {
            throw new RuntimeException("Booking is not confirmed");
        }

        if (booking.getPaymentStatus() != Booking.PaymentStatus.PAID) {
            throw new RuntimeException("Payment not completed");
        }

        booking.setCheckedIn(true);
        return bookingRepository.save(booking);
    }

    public BoardingPass generateBoardingPass(String bookingReference) {
        Booking booking = bookingRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getCheckedIn()) {
            throw new RuntimeException("Please check-in first");
        }

        Passenger passenger = booking.getPassengers().get(0);
        Flight flight = booking.getFlight();

        BoardingPass boardingPass = new BoardingPass();
        boardingPass.setBookingReference(booking.getBookingReference());
        boardingPass.setPassengerName(passenger.getFirstName() + " " + passenger.getLastName());
        boardingPass.setFlightNumber(flight.getFlightNumber());
        boardingPass.setSource(flight.getSource());
        boardingPass.setDestination(flight.getDestination());
        boardingPass.setDepartureTime(flight.getDepartureTime());
        boardingPass.setSeatNumber(passenger.getSeatNumber());
        boardingPass.setGate("A" + (int)(Math.random() * 20 + 1));
        boardingPass.setBoardingTime(flight.getDepartureTime().minusMinutes(30));

        return boardingPass;
    }

    public List<Booking> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bookingRepository.findByUser(user);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private String generateBookingReference() {
        return "BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}