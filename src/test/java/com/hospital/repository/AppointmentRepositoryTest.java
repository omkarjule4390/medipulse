package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class AppointmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    private Doctor doctor;
    private Patient patient;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        doctor = Doctor.builder()
                .name("Dr. Gregory House")
                .email("gregory.house@hospital.com")
                .phone("+1-555-432-1098")
                .specialization("Diagnostics")
                .experienceYears(20)
                .build();
        doctor = entityManager.persistAndFlush(doctor);

        patient = Patient.builder()
                .name("Alice Wonderland")
                .email("alice@example.com")
                .phone("+1-555-321-7654")
                .dateOfBirth(LocalDate.of(1995, 3, 20))
                .gender(Gender.FEMALE)
                .address("100 Wonderland Way")
                .build();
        patient = entityManager.persistAndFlush(patient);

        appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentDate(LocalDate.now().plusDays(2))
                .appointmentTime(LocalTime.of(10, 0))
                .reason("Complex Diagnostic Evaluation")
                .status(AppointmentStatus.SCHEDULED)
                .notes("Referred by general practitioner")
                .build();
        appointment = entityManager.persistAndFlush(appointment);
    }

    @Test
    @DisplayName("Verify existsDoctorConflict detects overlapping appointments for same doctor")
    void existsDoctorConflict_ReturnsTrueWhenOverlapping() {
        boolean conflict = appointmentRepository.existsDoctorConflict(
                doctor.getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                null);

        assertThat(conflict).isTrue();
    }

    @Test
    @DisplayName("Verify existsDoctorConflict ignores excluded appointment id during update")
    void existsDoctorConflict_IgnoresSelfDuringUpdate() {
        boolean conflict = appointmentRepository.existsDoctorConflict(
                doctor.getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getId());

        assertThat(conflict).isFalse();
    }

    @Test
    @DisplayName("Verify findAllWithDoctorAndPatient executes Fetch Join successfully")
    void findAllWithDoctorAndPatient_LoadsAssociationsEagerly() {
        List<Appointment> results = appointmentRepository.findAllWithDoctorAndPatient();

        assertThat(results).isNotEmpty();
        Appointment first = results.get(0);
        assertThat(first.getDoctor()).isNotNull();
        assertThat(first.getDoctor().getName()).isEqualTo("Dr. Gregory House");
        assertThat(first.getPatient()).isNotNull();
        assertThat(first.getPatient().getName()).isEqualTo("Alice Wonderland");
    }

    @Test
    @DisplayName("Verify findPatientsWithUpcomingAppointments finds patients with scheduled future appointments")
    void findPatientsWithUpcomingAppointments_Success() {
        List<Patient> patients = patientRepository.findPatientsWithUpcomingAppointments(LocalDate.now());

        assertThat(patients).hasSize(1);
        assertThat(patients.get(0).getName()).isEqualTo("Alice Wonderland");
    }

    @Test
    @DisplayName("Verify findBySpecialization finds matching doctors")
    void findBySpecialization_Success() {
        List<Doctor> doctors = doctorRepository.findBySpecialization("diagnostics");

        assertThat(doctors).hasSize(1);
        assertThat(doctors.get(0).getName()).isEqualTo("Dr. Gregory House");
    }
}
