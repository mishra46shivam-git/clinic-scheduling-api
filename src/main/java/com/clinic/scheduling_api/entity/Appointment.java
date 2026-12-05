package com.clinic.scheduling_api.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "appointments",
        indexes = {
                @Index(name = "idx_appointment_patient_created", columnList = "patient_id, created_at"),
                @Index(name = "idx_appointment_booking_ref", columnList = "booking_reference")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id", nullable = false, unique = true)
    private AppointmentSlot slot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.CONFIRMED;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 36)
    private String bookingReference;

    @Column(name = "reason_for_visit", columnDefinition = "TEXT")
    private String reasonForVisit;
}