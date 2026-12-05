package com.clinic.scheduling_api.repository;

import com.clinic.scheduling_api.entity.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query(value = "SELECT d FROM Doctor d JOIN FETCH d.user WHERE LOWER(d.specialization) = LOWER(:specialization) AND d.isActive = true",
            countQuery = "SELECT count(d) FROM Doctor d WHERE LOWER(d.specialization) = LOWER(:specialization) AND d.isActive = true")
    Page<Doctor> findBySpecializationIgnoreCase(@Param("specialization") String specialization, Pageable pageable);

    @Query(value = "SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.isActive = true",
            countQuery = "SELECT count(d) FROM Doctor d WHERE d.isActive = true")
    Page<Doctor> findAllActiveWithUser(Pageable pageable);

    @Query(value = "SELECT d FROM Doctor d JOIN FETCH d.user",
            countQuery = "SELECT count(d) FROM Doctor d")
    Page<Doctor> findAllWithUser(Pageable pageable);

    Optional<Doctor> findByUserEmail(String email);
}