package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.AppointmentResponse;
import com.clinic.scheduling_api.dto.BookAppointmentRequest;
import com.clinic.scheduling_api.entity.Appointment;
import com.clinic.scheduling_api.entity.AppointmentStatus;
import com.clinic.scheduling_api.entity.Patient;
import com.clinic.scheduling_api.entity.SlotStatus;
import com.clinic.scheduling_api.exception.ResourceNotFoundException;
import com.clinic.scheduling_api.repository.AppointmentRepository;
import com.clinic.scheduling_api.repository.AppointmentSlotRepository;
import com.clinic.scheduling_api.repository.PatientRepository;
import com.clinic.scheduling_api.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Endpoints for appointment lifecycle operations")
@SecurityRequirement(name = "BearerAuth")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentSlotRepository slotRepository;

    @PostMapping("/book")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book an appointment slot (Patient only)")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody BookAppointmentRequest request,
            Principal principal
    ) {
        Patient patient = patientRepository.findByUserEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getName()));

        AppointmentResponse response = appointmentService.bookAppointment(
                request.slotId(),
                patient.getId(),
                request.reasonForVisit()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Get logged-in patient's appointment history")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(Principal principal) {
        Patient patient = patientRepository.findByUserEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found for user: " + principal.getName()));

        List<AppointmentResponse> appointments = appointmentRepository.findAllByPatientIdWithDetails(patient.getId())
                .stream()
                .map(AppointmentResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(appointments);
    }

    @PatchMapping("/cancel/{bookingReference}")
    @PreAuthorize("hasRole('PATIENT')")
    @Transactional
    @Operation(summary = "Cancel an appointment and release its slot")
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @PathVariable String bookingReference,
            Principal principal
    ) {
        Appointment appointment = appointmentRepository.findByBookingReference(bookingReference)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + bookingReference));

        if (!appointment.getPatient().getUser().getEmail().equals(principal.getName())) {
            throw new AccessDeniedException("You can only cancel your own appointments.");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Appointment is already cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.getSlot().setStatus(SlotStatus.AVAILABLE);

        slotRepository.save(appointment.getSlot());
        Appointment saved = appointmentRepository.save(appointment);

        return ResponseEntity.ok(AppointmentResponse.fromEntity(saved));
    }
}