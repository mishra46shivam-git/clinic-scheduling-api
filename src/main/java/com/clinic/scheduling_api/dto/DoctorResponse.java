package com.clinic.scheduling_api.dto;

import com.clinic.scheduling_api.entity.Doctor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record DoctorResponse(
        @Schema(example = "1")
        Long id,

        @Schema(example = "Dr. Arun Sharma")
        String fullName,

        @Schema(example = "dr.arun.sharma@clinic.com")
        String email,

        @Schema(example = "Cardiology")
        String specialization,

        @Schema(example = "MCI-CARD-10492")
        String licenseNumber,

        @Schema(example = "1200.00")
        BigDecimal consultationFee,

        @Schema(example = "true")
        boolean isActive
) {
    public static DoctorResponse fromEntity(Doctor doctor) {
        return new DoctorResponse(
                doctor.getId(),
                doctor.getUser().getFirstName() + " " + doctor.getUser().getLastName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialization(),
                doctor.getLicenseNumber(),
                doctor.getConsultationFee(),
                doctor.isActive()
        );
    }
}