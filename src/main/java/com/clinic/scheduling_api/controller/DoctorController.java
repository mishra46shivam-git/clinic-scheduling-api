package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.DoctorResponse;
import com.clinic.scheduling_api.repository.DoctorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Endpoints for discovering doctors and clinical departments")
public class DoctorController {

    private final DoctorRepository doctorRepository;

    @GetMapping
    @Operation(summary = "Get paginated active doctors with optional department filter and sorting")
    public ResponseEntity<Page<DoctorResponse>> getDoctors(
            @Parameter(description = "Filter by department (e.g. Cardiology, Orthopedics, Neurology, Dermatology, Pediatrics, Oncology)", example = "Cardiology")
            @RequestParam(required = false) String specialization,

            @ParameterObject
            @PageableDefault(page = 0, size = 5, sort = "consultationFee", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<DoctorResponse> response;
        if (specialization != null && !specialization.isBlank()) {
            response = doctorRepository.findBySpecializationIgnoreCase(specialization.trim(), pageable)
                    .map(DoctorResponse::fromEntity);
        } else {
            response = doctorRepository.findAllActiveWithUser(pageable)
                    .map(DoctorResponse::fromEntity);
        }
        return ResponseEntity.ok(response);
    }
}