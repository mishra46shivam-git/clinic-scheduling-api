package com.clinic.scheduling_api.config;

import com.clinic.scheduling_api.entity.*;
import com.clinic.scheduling_api.repository.AppointmentSlotRepository;
import com.clinic.scheduling_api.repository.DoctorRepository;
import com.clinic.scheduling_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentSlotRepository slotRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (doctorRepository.count() == 0) {
            log.info("Seeding realistic Indian doctors across multiple departments...");

            createDoctor("dr.arun.sharma@clinic.com", "Dr. Arun", "Sharma",
                    "Cardiology", "MCI-CARD-10492", new BigDecimal("1200.00"));
            createDoctor("dr.sunita.rao@clinic.com", "Dr. Sunita", "Rao",
                    "Cardiology", "MCI-CARD-11930", new BigDecimal("1350.00"));

            createDoctor("dr.priya.patel@clinic.com", "Dr. Priya", "Patel",
                    "Orthopedics", "MCI-ORTH-20911", new BigDecimal("1000.00"));
            createDoctor("dr.manoj.deshmukh@clinic.com", "Dr. Manoj", "Deshmukh",
                    "Orthopedics", "MCI-ORTH-21844", new BigDecimal("1100.00"));

            createDoctor("dr.rajesh.verma@clinic.com", "Dr. Rajesh", "Verma",
                    "Neurology", "MCI-NEUR-33019", new BigDecimal("1500.00"));
            createDoctor("dr.kavita.nair@clinic.com", "Dr. Kavita", "Nair",
                    "Neurology", "MCI-NEUR-34502", new BigDecimal("1600.00"));

            createDoctor("dr.vikram.singh@clinic.com", "Dr. Vikram", "Singh",
                    "Pediatrics", "MCI-PED-55102", new BigDecimal("800.00"));
            createDoctor("dr.pooja.joshi@clinic.com", "Dr. Pooja", "Joshi",
                    "Pediatrics", "MCI-PED-56218", new BigDecimal("850.00"));

            createDoctor("dr.ananya.iyer@clinic.com", "Dr. Ananya", "Iyer",
                    "Dermatology", "MCI-DERM-41820", new BigDecimal("900.00"));
            createDoctor("dr.rohit.kapoor@clinic.com", "Dr. Rohit", "Kapoor",
                    "Dermatology", "MCI-DERM-42991", new BigDecimal("950.00"));
        }

        // Seed Super Admin if missing
        if (!userRepository.existsByEmail("admin@clinic.com")) {
            userRepository.save(User.builder()
                    .firstName("Super")
                    .lastName("Admin")
                    .email("admin@clinic.com")
                    .passwordHash(passwordEncoder.encode("AdminSecure123!"))
                    .role(Role.ROLE_ADMIN)
                    .build());
            log.info("Admin user created: admin@clinic.com / AdminSecure123!");
        }

        // Ensure rolling 4-day future slots always exist for active doctors
        LocalDate today = LocalDate.now(ZoneId.of("UTC"));
        ZonedDateTime nowUtc = ZonedDateTime.now(ZoneId.of("UTC"));
        ZonedDateTime windowEnd = nowUtc.plusDays(5);

        List<Doctor> allDoctors = doctorRepository.findAll();
        int seededCount = 0;
        for (Doctor doctor : allDoctors) {
            if (!doctor.isActive()) continue;
            List<AppointmentSlot> upcoming = slotRepository.findAvailableSlots(
                    doctor.getId(), SlotStatus.AVAILABLE, nowUtc, windowEnd);
            if (upcoming.isEmpty()) {
                for (int d = 1; d <= 4; d++) {
                    generateSlotsForDoctor(doctor, today.plusDays(d));
                }
                seededCount++;
            }
        }

        if (seededCount > 0) {
            log.info("Generated fresh rolling 4-day appointment slots for {} doctors.", seededCount);
        }
    }

    private Doctor createDoctor(String email, String firstName, String lastName,
                                String specialization, String license, BigDecimal fee) {
        User user = userRepository.findByEmail(email).orElseGet(() ->
                userRepository.save(User.builder()
                        .email(email)
                        .firstName(firstName)
                        .lastName(lastName)
                        .passwordHash(passwordEncoder.encode("DoctorPass123!"))
                        .role(Role.ROLE_DOCTOR)
                        .build())
        );

        return doctorRepository.save(Doctor.builder()
                .user(user)
                .specialization(specialization)
                .licenseNumber(license)
                .consultationFee(fee)
                .build());
    }

    private void generateSlotsForDoctor(Doctor doctor, LocalDate date) {
        ZoneId zone = ZoneId.of("UTC");
        LocalTime[] slotStarts = {
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                LocalTime.of(12, 0),
                LocalTime.of(15, 0),
                LocalTime.of(17, 30)
        };

        for (LocalTime start : slotStarts) {
            ZonedDateTime startUtc = date.atTime(start).atZone(zone);
            ZonedDateTime endUtc = startUtc.plusMinutes(30);

            if (!slotRepository.existsOverlappingSlot(doctor.getId(), startUtc, endUtc)) {
                slotRepository.save(AppointmentSlot.builder()
                        .doctor(doctor)
                        .startTime(startUtc)
                        .endTime(endUtc)
                        .status(SlotStatus.AVAILABLE)
                        .build());
            }
        }
    }
}