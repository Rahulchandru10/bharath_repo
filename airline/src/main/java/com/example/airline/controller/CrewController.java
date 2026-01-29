package com.example.airline.controller;

import com.example.airline.model.Crew;
import com.example.airline.service.CrewService;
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
@RequestMapping("/api/crew")
@Tag(name = "Crew Management", description = "APIs for managing crew members")
public class CrewController {

    @Autowired
    private CrewService crewService;

    @Operation(summary = "Create crew member", description = "Add a new crew member")
    @PostMapping
    public ResponseEntity<?> createCrew(@RequestBody Crew crew) {
        try {
            Crew created = crewService.createCrew(crew);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Delete crew member", description = "Remove a crew member")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCrew(@PathVariable Long id) {
        try {
            crewService.deleteCrew(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @Operation(summary = "Get all crew members", description = "Retrieve all crew members")
    @GetMapping
    public ResponseEntity<List<Crew>> getAllCrew() {
        return ResponseEntity.ok(crewService.getAllCrew());
    }

    @Operation(summary = "Get available crew", description = "Retrieve available crew members")
    @GetMapping("/available")
    public ResponseEntity<List<Crew>> getAvailableCrew() {
        return ResponseEntity.ok(crewService.getAvailableCrew());
    }
}