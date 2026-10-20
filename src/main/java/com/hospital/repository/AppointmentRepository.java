package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.entity.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);

    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.doctor.id = :doctorId
        AND a.appointmentDate = :appointmentDate
        AND a.appointmentTime = :appointmentTime
        AND a.status <> com.hospital.entity.enums.AppointmentStatus.CANCELLED
        AND (:excludeAppointmentId IS NULL OR a.id <> :excludeAppointmentId)
    """)
    boolean existsDoctorConflict(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime,
            @Param("excludeAppointmentId") Long excludeAppointmentId);

    @Query("""
        SELECT COUNT(a) > 0
        FROM Appointment a
        WHERE a.patient.id = :patientId
        AND a.appointmentDate = :appointmentDate
        AND a.appointmentTime = :appointmentTime
        AND a.status <> com.hospital.entity.enums.AppointmentStatus.CANCELLED
        AND (:excludeAppointmentId IS NULL OR a.id <> :excludeAppointmentId)
    """)
    boolean existsPatientConflict(
            @Param("patientId") Long patientId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime,
            @Param("excludeAppointmentId") Long excludeAppointmentId);

    /**
     * Optimized query solving the N+1 problem by eagerly fetching doctor and patient in a single SQL query
     */
    @Query("""
        SELECT DISTINCT a
        FROM Appointment a
        JOIN FETCH a.doctor
        JOIN FETCH a.patient
        ORDER BY a.appointmentDate ASC, a.appointmentTime ASC
    """)
    List<Appointment> findAllWithDoctorAndPatient();

    /**
     * Naive query demonstrating the N+1 query problem when associations are accessed lazily
     */
    @Query("SELECT a FROM Appointment a ORDER BY a.appointmentDate ASC, a.appointmentTime ASC")
    List<Appointment> findAllNaive();

    @Query("""
        SELECT a
        FROM Appointment a
        JOIN FETCH a.doctor
        JOIN FETCH a.patient
        WHERE a.doctor.id = :doctorId
        AND a.appointmentDate >= :fromDate
        ORDER BY a.appointmentDate ASC, a.appointmentTime ASC
    """)
    List<Appointment> findUpcomingAppointmentsByDoctor(
            @Param("doctorId") Long doctorId,
            @Param("fromDate") LocalDate fromDate);
}
