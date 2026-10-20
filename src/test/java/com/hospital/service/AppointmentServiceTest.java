package com.hospital.service;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.entity.enums.Gender;
import com.hospital.exception.BusinessException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @Spy
    private AppointmentMapper appointmentMapper = new AppointmentMapper();

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Doctor sampleDoctor;
    private Patient samplePatient;
    private Appointment sampleAppointment;
    private AppointmentRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleDoctor = Doctor.builder()
                .id(1L)
                .name("Dr. Sarah Connor")
                .email("sarah.connor@hospital.com")
                .phone("+1-555-987-6543")
                .specialization("Cardiology")
                .experienceYears(12)
                .build();

        samplePatient = Patient.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("+1-555-123-4567")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .build();

        LocalDate futureDate = LocalDate.now().plusDays(5);
        LocalTime time = LocalTime.of(10, 30);

        sampleAppointment = Appointment.builder()
                .id(1L)
                .doctor(sampleDoctor)
                .patient(samplePatient)
                .appointmentDate(futureDate)
                .appointmentTime(time)
                .reason("Routine Consultation")
                .status(AppointmentStatus.SCHEDULED)
                .notes("Morning slot")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = AppointmentRequest.builder()
                .doctorId(1L)
                .patientId(1L)
                .appointmentDate(futureDate)
                .appointmentTime(time)
                .reason("Routine Consultation")
                .status(AppointmentStatus.SCHEDULED)
                .notes("Morning slot")
                .build();
    }

    @Test
    @DisplayName("Create appointment successfully when doctor and patient are available")
    void createAppointment_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(appointmentRepository.existsDoctorConflict(eq(1L), any(LocalDate.class), any(LocalTime.class), eq(null)))
                .thenReturn(false);
        when(appointmentRepository.existsPatientConflict(eq(1L), any(LocalDate.class), any(LocalTime.class), eq(null)))
                .thenReturn(false);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(sampleAppointment);

        AppointmentResponse response = appointmentService.createAppointment(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    @DisplayName("Create appointment throws BusinessException when appointment is scheduled in the past")
    void createAppointment_PastDate_ThrowsBusinessException() {
        AppointmentRequest pastRequest = AppointmentRequest.builder()
                .doctorId(1L)
                .patientId(1L)
                .appointmentDate(LocalDate.now().minusDays(1))
                .appointmentTime(LocalTime.of(10, 0))
                .reason("Past checkup")
                .build();

        assertThatThrownBy(() -> appointmentService.createAppointment(pastRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cannot be scheduled in the past");
    }

    @Test
    @DisplayName("Create appointment throws ResourceNotFoundException when doctor does not exist")
    void createAppointment_DoctorNotFound_ThrowsException() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.createAppointment(sampleRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Doctor not found with id: 1");
    }

    @Test
    @DisplayName("Create appointment throws ResourceNotFoundException when patient does not exist")
    void createAppointment_PatientNotFound_ThrowsException() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> appointmentService.createAppointment(sampleRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with id: 1");
    }

    @Test
    @DisplayName("Create appointment throws BusinessException when doctor has conflicting appointment")
    void createAppointment_DoctorConflict_ThrowsBusinessException() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(appointmentRepository.existsDoctorConflict(eq(1L), any(LocalDate.class), any(LocalTime.class), eq(null)))
                .thenReturn(true);

        assertThatThrownBy(() -> appointmentService.createAppointment(sampleRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already has an active appointment scheduled");
    }

    @Test
    @DisplayName("Create appointment throws BusinessException when patient has conflicting appointment")
    void createAppointment_PatientConflict_ThrowsBusinessException() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(appointmentRepository.existsDoctorConflict(eq(1L), any(LocalDate.class), any(LocalTime.class), eq(null)))
                .thenReturn(false);
        when(appointmentRepository.existsPatientConflict(eq(1L), any(LocalDate.class), any(LocalTime.class), eq(null)))
                .thenReturn(true);

        assertThatThrownBy(() -> appointmentService.createAppointment(sampleRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Patient John Doe already has an active appointment");
    }

    @Test
    @DisplayName("Update appointment throws BusinessException when attempting to mark CANCELLED as COMPLETED")
    void updateAppointment_CancelledToCompleted_ThrowsBusinessException() {
        sampleAppointment.setStatus(AppointmentStatus.CANCELLED);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(sampleAppointment));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));

        sampleRequest.setStatus(AppointmentStatus.COMPLETED);

        assertThatThrownBy(() -> appointmentService.updateAppointment(1L, sampleRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cancelled appointments cannot be marked as COMPLETED directly");
    }

    @Test
    @DisplayName("Update appointment throws BusinessException when attempting to reschedule COMPLETED appointment")
    void updateAppointment_CompletedReschedule_ThrowsBusinessException() {
        sampleAppointment.setStatus(AppointmentStatus.COMPLETED);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(sampleAppointment));
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));

        sampleRequest.setStatus(AppointmentStatus.COMPLETED);
        sampleRequest.setAppointmentDate(sampleAppointment.getAppointmentDate().plusDays(2));

        assertThatThrownBy(() -> appointmentService.updateAppointment(1L, sampleRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Completed appointments cannot be rescheduled");
    }

    @Test
    @DisplayName("Get appointment by ID successfully")
    void getAppointmentById_Success() {
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(sampleAppointment));

        AppointmentResponse response = appointmentService.getAppointmentById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getDoctorName()).isEqualTo("Dr. Sarah Connor");
        assertThat(response.getPatientName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Delete appointment successfully when exists")
    void deleteAppointment_Success() {
        when(appointmentRepository.existsById(1L)).thenReturn(true);

        appointmentService.deleteAppointment(1L);

        verify(appointmentRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Filter appointments dynamically using JPA Specification")
    void filterAppointments_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Appointment> page = new PageImpl<>(List.of(sampleAppointment), pageable, 1);
        when(appointmentRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);

        PageResponse<AppointmentResponse> response = appointmentService.filterAppointments(
                1L, 1L, AppointmentStatus.SCHEDULED, sampleAppointment.getAppointmentDate(), pageable);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
    }
}
