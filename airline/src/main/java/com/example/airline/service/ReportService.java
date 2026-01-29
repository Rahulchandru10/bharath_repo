package com.example.airline.service;

import com.example.airline.model.Booking;
import com.example.airline.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    @Autowired
    private BookingRepository bookingRepository;

    public Map<String, Object> generateBookingReport() {
        List<Booking> allBookings = bookingRepository.findAll();

        long totalBookings = allBookings.size();
        long confirmedBookings = allBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED)
                .count();
        long cancelledBookings = allBookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CANCELLED)
                .count();

        double totalRevenue = allBookings.stream()
                .filter(b -> b.getPaymentStatus() == Booking.PaymentStatus.PAID)
                .mapToDouble(Booking::getTotalAmount)
                .sum();

        Map<String, Object> report = new HashMap<>();
        report.put("totalBookings", totalBookings);
        report.put("confirmedBookings", confirmedBookings);
        report.put("cancelledBookings", cancelledBookings);
        report.put("totalRevenue", totalRevenue);
        report.put("bookings", allBookings);

        return report;
    }
}