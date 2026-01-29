package com.example.airline.repository;

import com.example.airline.model.Aircraft;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AircraftRepository extends JpaRepository<Aircraft, Long> {
    Optional<Aircraft> findByAircraftNumber(String aircraftNumber);
    List<Aircraft> findByStatus(Aircraft.Status status);
    boolean existsByAircraftNumber(String aircraftNumber);
}