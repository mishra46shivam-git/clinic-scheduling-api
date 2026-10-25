package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.DoctorResponse;
import com.clinic.scheduling_api.dto.RegisterDoctorRequest;
import com.clinic.scheduling_api.entity.Doctor;
import com.clinic.scheduling_api.entity.Role;
import com.clinic.scheduling_api.entity.User;
import com.clinic.scheduling_api.exception.ResourceNotFoundException;
import com.clinic.scheduling_api.repository.DoctorRepository;
import com.clinic.scheduling_api.repository.UserRepository;
import com.clinic.scheduling_api.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Operations", description = "Endpoints for clinic administrators to manage staff and schedules")
@SecurityRequirement(name = "BearerAuth")
public class AdminController {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final AppointmentService appointmentService;

    @PostMapping("/doctors")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Onboard a new doctor (Admin only)")
    @Transactional
    public ResponseEntity<DoctorResponse> registerDoctor(@Valid @RequestBody RegisterDoctorRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered: " + req.email());
        }

        User user = userRepository.save(User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(Role.ROLE_DOCTOR)
                .build());

        Doctor doctor = doctorRepository.save(Doctor.builder()
                .user(user)
                .specialization(req.specialization())
                .licenseNumber(req.licenseNumber())
                .consultationFee(req.consultationFee())
                .isActive(true)
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body(DoctorResponse.fromEntity(doctor));
    }

    @PatchMapping("/doctors/{doctorId}/status")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Soft-delete or toggle doctor active status (Admin only)")
    @Transactional
    public ResponseEntity<DoctorResponse> updateDoctorStatus(
            @PathVariable Long doctorId,
            @RequestParam boolean active
    ) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));

        doctor.setActive(active);
        Doctor updated = doctorRepository.save(doctor);
        return ResponseEntity.ok(DoctorResponse.fromEntity(updated));
    }

    @DeleteMapping("/slots/{slotId}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Delete an unbooked slot (Admin only)")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long slotId) {
        appointmentService.deleteSlotByAdmin(slotId);
        return ResponseEntity.noContent().build();
    }
}