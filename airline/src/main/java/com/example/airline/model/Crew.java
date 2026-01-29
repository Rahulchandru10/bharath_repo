package com.example.airline.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "crew")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Crew {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String employeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CrewRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CrewStatus status = CrewStatus.AVAILABLE;

    @Column(nullable = false)
    private String email;

    private String phone;

    public enum CrewRole {
        PILOT, CO_PILOT, FLIGHT_ATTENDANT, GROUND_STAFF
    }

    public enum CrewStatus {
        AVAILABLE, ASSIGNED, ON_LEAVE
    }
}