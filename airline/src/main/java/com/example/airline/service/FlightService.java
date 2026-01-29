package com.example.airline.service;

import com.example.airline.dto.FlightSearchRequest;
import com.example.airline.model.Aircraft;
import com.example.airline.model.Crew;
import com.example.airline.model.Flight;
import com.example.airline.repository.AircraftRepository;
import com.example.airline.repository.CrewRepository;
import com.example.airline.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Service
public class FlightService {

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private AircraftRepository aircraftRepository;

    @Autowired
    private CrewRepository crewRepository;

    public Flight createFlight(Flight flight) {
        Aircraft aircraft = aircraftRepository.findById(flight.getAircraft().getId())
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        flight.setAircraft(aircraft);
        flight.setAvailableSeats(aircraft.getCapacity());
        flight.setStatus(Flight.FlightStatus.SCHEDULED);

        return flightRepository.save(flight);
    }

    public Flight updateFlight(Long id, Flight flight) {
        Flight existing = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        existing.setSource(flight.getSource());
        existing.setDestination(flight.getDestination());
        existing.setDepartureTime(flight.getDepartureTime());
        existing.setArrivalTime(flight.getArrivalTime());
        existing.setPrice(flight.getPrice());

        if (flight.getAircraft() != null) {
            Aircraft aircraft = aircraftRepository.findById(flight.getAircraft().getId())
                    .orElseThrow(() -> new RuntimeException("Aircraft not found"));
            existing.setAircraft(aircraft);
        }

        return flightRepository.save(existing);
    }

    public void deleteFlight(Long id) {
        if (!flightRepository.existsById(id)) {
            throw new RuntimeException("Flight not found");
        }
        flightRepository.deleteById(id);
    }

    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found"));
    }

    public List<Flight> searchFlights(FlightSearchRequest request) {
        LocalDateTime startOfDay = request.getTravelDate().atStartOfDay();
        LocalDateTime endOfDay = request.getTravelDate().atTime(LocalTime.MAX);

        return flightRepository.searchFlights(
                request.getSource(),
                request.getDestination(),
                startOfDay,
                endOfDay
        );
    }

    @Transactional
    public Flight assignCrew(Long flightId, Set<Long> crewIds) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        for (Long crewId : crewIds) {
            Crew crew = crewRepository.findById(crewId)
                    .orElseThrow(() -> new RuntimeException("Crew not found: " + crewId));

            flight.getAssignedCrew().add(crew);
            crew.setStatus(Crew.CrewStatus.ASSIGNED);
            crewRepository.save(crew);
        }

        // Check if flight is ready (has required crew)
        if (checkFlightReadiness(flight)) {
            flight.setStatus(Flight.FlightStatus.READY);
        }

        return flightRepository.save(flight);
    }

    private boolean checkFlightReadiness(Flight flight) {
        long pilotCount = flight.getAssignedCrew().stream()
                .filter(c -> c.getRole() == Crew.CrewRole.PILOT)
                .count();

        long coPilotCount = flight.getAssignedCrew().stream()
                .filter(c -> c.getRole() == Crew.CrewRole.CO_PILOT)
                .count();

        long attendantCount = flight.getAssignedCrew().stream()
                .filter(c -> c.getRole() == Crew.CrewRole.FLIGHT_ATTENDANT)
                .count();

        return pilotCount >= 1 && coPilotCount >= 1 && attendantCount >= 2;
    }
}