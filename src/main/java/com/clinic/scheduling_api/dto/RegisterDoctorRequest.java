package com.clinic.scheduling_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RegisterDoctorRequest(
        @NotBlank @Schema(example = "Sanjay") String firstName,
        @NotBlank @Schema(example = "Gupta") String lastName,
        @Email @NotBlank @Schema(example = "dr.sanjay.gupta@clinic.com") String email,
        @NotBlank @Schema(example = "DoctorPass123!") String password,
        @NotBlank @Schema(example = "Oncology") String specialization,
        @NotBlank @Schema(example = "MCI-ONCO-77182") String licenseNumber,
        @NotNull @Positive @Schema(example = "1400.00") BigDecimal consultationFee
) {}
