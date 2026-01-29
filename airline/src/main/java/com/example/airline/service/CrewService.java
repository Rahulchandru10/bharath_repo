package com.example.airline.service;


import com.example.airline.model.Crew;
import com.example.airline.repository.CrewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CrewService {

    @Autowired
    private CrewRepository crewRepository;

    public Crew createCrew(Crew crew) {
        if (crewRepository.existsByEmployeeId(crew.getEmployeeId())) {
            throw new RuntimeException("Employee ID already exists");
        }
        crew.setStatus(Crew.CrewStatus.AVAILABLE);
        return crewRepository.save(crew);
    }

    public void deleteCrew(Long id) {
        Crew crew = crewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crew not found"));

        if (crew.getStatus() == Crew.CrewStatus.ASSIGNED) {
            throw new RuntimeException("Cannot delete assigned crew member");
        }

        crewRepository.deleteById(id);
    }

    public List<Crew> getAllCrew() {
        return crewRepository.findAll();
    }

    public List<Crew> getAvailableCrew() {
        return crewRepository.findByStatus(Crew.CrewStatus.AVAILABLE);
    }

    public Crew getCrewById(Long id) {
        return crewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Crew not found"));
    }
}