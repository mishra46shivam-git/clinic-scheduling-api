package com.clinic.scheduling_api.repository;

import com.clinic.scheduling_api.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE LOWER(d.specialization) = LOWER(:specialization) AND d.isActive = true")
    List<Doctor> findBySpecializationIgnoreCase(@Param("specialization") String specialization);

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user WHERE d.isActive = true")
    List<Doctor> findAllActiveWithUser();

    @Query("SELECT d FROM Doctor d JOIN FETCH d.user")
    List<Doctor> findAllWithUser();

    Optional<Doctor> findByUserEmail(String email);
}