package com.example.airline.repository;

import com.example.airline.model.Crew;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CrewRepository extends JpaRepository<Crew, Long> {
    Optional<Crew> findByEmployeeId(String employeeId);
    List<Crew> findByStatus(Crew.CrewStatus status);
    List<Crew> findByRole(Crew.CrewRole role);
    boolean existsByEmployeeId(String employeeId);
}