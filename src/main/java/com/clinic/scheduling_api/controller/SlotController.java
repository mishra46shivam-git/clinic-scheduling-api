package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.CreateSlotRequest;
import com.clinic.scheduling_api.dto.SlotResponse;
import com.clinic.scheduling_api.entity.AppointmentSlot;
import com.clinic.scheduling_api.entity.SlotStatus;
import com.clinic.scheduling_api.repository.AppointmentSlotRepository;
import com.clinic.scheduling_api.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/slots")
@RequiredArgsConstructor
@Tag(name = "Slots", description = "Endpoints for managing and querying appointment slots")
public class SlotController {

    private final AppointmentService appointmentService;
    private final AppointmentSlotRepository slotRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN') or hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_DOCTOR')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Create an appointment slot (Doctor or Admin only)")
    public ResponseEntity<SlotResponse> createSlot(@Valid @RequestBody CreateSlotRequest request) {
        AppointmentSlot createdSlot = appointmentService.createSlot(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(SlotResponse.fromEntity(createdSlot));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available slots for a doctor in a time window (Public - Auto-excludes past time)")
    public ResponseEntity<List<SlotResponse>> getAvailableSlots(
            @Parameter(description = "ID of the doctor", example = "1")
            @RequestParam Long doctorId,

            @Parameter(description = "Start UTC date-time (ISO-8601)", example = "2026-10-24T00:00:00Z")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime start,

            @Parameter(description = "End UTC date-time (ISO-8601)", example = "2026-10-31T23:59:59Z")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) ZonedDateTime end
    ) {
        // Automatic Defense: Clamp start time to NOW so past slots are never shown to patients
        ZonedDateTime nowUtc = ZonedDateTime.now(ZoneId.of("UTC"));
        ZonedDateTime effectiveStart = start.isBefore(nowUtc) ? nowUtc : start;

        if (end.isBefore(effectiveStart)) {
            return ResponseEntity.ok(List.of());
        }

        List<SlotResponse> slots = slotRepository
                .findAvailableSlots(doctorId, SlotStatus.AVAILABLE, effectiveStart, end)
                .stream()
                .map(SlotResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(slots);
    }
}