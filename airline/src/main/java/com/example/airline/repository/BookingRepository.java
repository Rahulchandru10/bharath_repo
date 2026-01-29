package com.example.airline.repository;

import com.example.airline.model.Booking;
import com.example.airline.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByUser(User user);
    List<Booking> findByStatus(Booking.BookingStatus status);
}