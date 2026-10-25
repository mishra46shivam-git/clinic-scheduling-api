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
        if (doctorRepository.count() > 0) {
            log.info("Doctors already seeded in database. Skipping seeder.");
            return;
        }

        log.info("Seeding realistic Indian doctors across multiple departments...");

        // 1. Cardiology (2 Doctors)
        Doctor c1 = createDoctor("dr.arun.sharma@clinic.com", "Dr. Arun", "Sharma",
                "Cardiology", "MCI-CARD-10492", new BigDecimal("1200.00"));
        Doctor c2 = createDoctor("dr.sunita.rao@clinic.com", "Dr. Sunita", "Rao",
                "Cardiology", "MCI-CARD-11930", new BigDecimal("1350.00"));

        // 2. Orthopedics (2 Doctors)
        Doctor o1 = createDoctor("dr.priya.patel@clinic.com", "Dr. Priya", "Patel",
                "Orthopedics", "MCI-ORTH-20911", new BigDecimal("1000.00"));
        Doctor o2 = createDoctor("dr.manoj.deshmukh@clinic.com", "Dr. Manoj", "Deshmukh",
                "Orthopedics", "MCI-ORTH-21844", new BigDecimal("1100.00"));

        // 3. Neurology (2 Doctors)
        Doctor n1 = createDoctor("dr.rajesh.verma@clinic.com", "Dr. Rajesh", "Verma",
                "Neurology", "MCI-NEUR-33019", new BigDecimal("1500.00"));
        Doctor n2 = createDoctor("dr.kavita.nair@clinic.com", "Dr. Kavita", "Nair",
                "Neurology", "MCI-NEUR-34502", new BigDecimal("1600.00"));

        // 4. Pediatrics (2 Doctors)
        Doctor p1 = createDoctor("dr.vikram.singh@clinic.com", "Dr. Vikram", "Singh",
                "Pediatrics", "MCI-PED-55102", new BigDecimal("800.00"));
        Doctor p2 = createDoctor("dr.pooja.joshi@clinic.com", "Dr. Pooja", "Joshi",
                "Pediatrics", "MCI-PED-56218", new BigDecimal("850.00"));

        // 5. Dermatology (2 Doctors)
        Doctor d1 = createDoctor("dr.ananya.iyer@clinic.com", "Dr. Ananya", "Iyer",
                "Dermatology", "MCI-DERM-41820", new BigDecimal("900.00"));
        Doctor d2 = createDoctor("dr.rohit.kapoor@clinic.com", "Dr. Rohit", "Kapoor",
                "Dermatology", "MCI-DERM-42991", new BigDecimal("950.00"));

        // Seed slots for tomorrow and day-after-tomorrow for all doctors
        LocalDate today = LocalDate.now();
        List<Doctor> allDoctors = List.of(c1, c2, o1, o2, n1, n2, p1, p2, d1, d2);
        allDoctors.forEach(doctor -> {
            generateSlotsForDoctor(doctor, today.plusDays(1));
            generateSlotsForDoctor(doctor, today.plusDays(2));
        });

        // Seed a Clinic Super Administrator account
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

        log.info("Initialized 10 Indian doctors across 5 departments with live schedule slots.");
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
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                LocalTime.of(11, 30),
                LocalTime.of(14, 0),
                LocalTime.of(15, 30)
        };

        for (LocalTime start : slotStarts) {
            ZonedDateTime startUtc = date.atTime(start).atZone(zone);
            ZonedDateTime endUtc = startUtc.plusMinutes(30);

            slotRepository.save(AppointmentSlot.builder()
                    .doctor(doctor)
                    .startTime(startUtc)
                    .endTime(endUtc)
                    .status(SlotStatus.AVAILABLE)
                    .build());
        }
    }
}