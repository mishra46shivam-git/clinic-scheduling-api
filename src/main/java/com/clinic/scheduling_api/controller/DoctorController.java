package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.DoctorResponse;
import com.clinic.scheduling_api.repository.DoctorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Endpoints for discovering doctors and clinical departments")
public class DoctorController {

    private final DoctorRepository doctorRepository;

    @GetMapping
    @Operation(summary = "Get all active doctors or filter by department/specialization")
    public ResponseEntity<List<DoctorResponse>> getDoctors(
            @Parameter(description = "Filter by department, e.g. Cardiology, Orthopedics, Neurology, Dermatology, Pediatrics, Oncology", example = "Cardiology")
            @RequestParam(required = false) String specialization
    ) {
        List<DoctorResponse> doctors;
        if (specialization != null && !specialization.isBlank()) {
            doctors = doctorRepository.findBySpecializationIgnoreCase(specialization.trim())
                    .stream()
                    .map(DoctorResponse::fromEntity)
                    .toList();
        } else {
            doctors = doctorRepository.findAllActiveWithUser()
                    .stream()
                    .map(DoctorResponse::fromEntity)
                    .toList();
        }
        return ResponseEntity.ok(doctors);
    }
}