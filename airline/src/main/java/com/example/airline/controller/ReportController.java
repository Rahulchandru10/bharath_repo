package com.example.airline.controller;


import com.example.airline.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "APIs for generating reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Operation(summary = "Get booking report", description = "Generate comprehensive booking report")
    @GetMapping("/bookings")
    public ResponseEntity<Map<String, Object>> getBookingReport() {
        return ResponseEntity.ok(reportService.generateBookingReport());
    }
}