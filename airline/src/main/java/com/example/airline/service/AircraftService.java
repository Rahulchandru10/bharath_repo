package com.example.airline.service;

import com.example.airline.model.Aircraft;
import com.example.airline.repository.AircraftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AircraftService {

    @Autowired
    private AircraftRepository aircraftRepository;

    public Aircraft createAircraft(Aircraft aircraft) {
        if (aircraftRepository.existsByAircraftNumber(aircraft.getAircraftNumber())) {
            throw new RuntimeException("Aircraft number already exists");
        }
        return aircraftRepository.save(aircraft);
    }

    public Aircraft updateAircraft(Long id, Aircraft aircraft) {
        Aircraft existing = aircraftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));

        existing.setModel(aircraft.getModel());
        existing.setCapacity(aircraft.getCapacity());
        existing.setStatus(aircraft.getStatus());

        return aircraftRepository.save(existing);
    }

    public void deleteAircraft(Long id) {
        if (!aircraftRepository.existsById(id)) {
            throw new RuntimeException("Aircraft not found");
        }
        aircraftRepository.deleteById(id);
    }

    public List<Aircraft> getAllAircraft() {
        return aircraftRepository.findAll();
    }

    public List<Aircraft> getAvailableAircraft() {
        return aircraftRepository.findByStatus(Aircraft.Status.AVAILABLE);
    }

    public Aircraft getAircraftById(Long id) {
        return aircraftRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aircraft not found"));
    }
}