package com.hospital.repository;

import com.hospital.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    Page<Patient> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Patient> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    @Query("""
        SELECT DISTINCT p
        FROM Patient p
        JOIN p.appointments a
        WHERE a.appointmentDate >= :fromDate
        AND a.status = com.hospital.entity.enums.AppointmentStatus.SCHEDULED
        ORDER BY p.name ASC
    """)
    List<Patient> findPatientsWithUpcomingAppointments(@Param("fromDate") LocalDate fromDate);
}
