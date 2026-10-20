package com.hospital.service;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.Gender;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.PatientMapper;
import com.hospital.repository.PatientRepository;
import com.hospital.service.impl.PatientServiceImpl;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Spy
    private PatientMapper patientMapper = new PatientMapper();

    @InjectMocks
    private PatientServiceImpl patientService;

    private Patient samplePatient;
    private PatientRequest sampleRequest;

    @BeforeEach
    void setUp() {
        samplePatient = Patient.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("+1-555-123-4567")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .address("123 Main St, New York")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = PatientRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("+1-555-123-4567")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .address("123 Main St, New York")
                .build();
    }

    @Test
    @DisplayName("Create patient successfully when email is unique")
    void createPatient_Success() {
        when(patientRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenReturn(samplePatient);

        PatientResponse response = patientService.createPatient(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    @DisplayName("Create patient throws DuplicateResourceException when email already exists")
    void createPatient_DuplicateEmail_ThrowsException() {
        when(patientRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> patientService.createPatient(sampleRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Patient already exists with email: john.doe@example.com");
    }

    @Test
    @DisplayName("Get patient by ID successfully")
    void getPatientById_Success() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));

        PatientResponse response = patientService.getPatientById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Get patient by ID throws ResourceNotFoundException when patient does not exist")
    void getPatientById_NotFound_ThrowsException() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> patientService.getPatientById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with id: 99");
    }

    @Test
    @DisplayName("Update patient successfully")
    void updatePatient_Success() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(patientRepository.existsByEmailAndIdNot("john.doe@example.com", 1L)).thenReturn(false);
        when(patientRepository.save(any(Patient.class))).thenReturn(samplePatient);

        PatientResponse response = patientService.updatePatient(1L, sampleRequest);

        assertThat(response).isNotNull();
        verify(patientRepository).save(samplePatient);
    }

    @Test
    @DisplayName("Update patient throws DuplicateResourceException if email belongs to another patient")
    void updatePatient_DuplicateEmail_ThrowsException() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(samplePatient));
        when(patientRepository.existsByEmailAndIdNot("john.doe@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> patientService.updatePatient(1L, sampleRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Another patient already exists with email");
    }

    @Test
    @DisplayName("Delete patient successfully when patient exists")
    void deletePatient_Success() {
        when(patientRepository.existsById(1L)).thenReturn(true);

        patientService.deletePatient(1L);

        verify(patientRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Delete patient throws ResourceNotFoundException when patient does not exist")
    void deletePatient_NotFound_ThrowsException() {
        when(patientRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> patientService.deletePatient(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Patient not found with id: 99");
    }

    @Test
    @DisplayName("Get all patients with pagination")
    void getAllPatients_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> page = new PageImpl<>(List.of(samplePatient), pageable, 1);
        when(patientRepository.findAll(pageable)).thenReturn(page);

        PageResponse<PatientResponse> response = patientService.getAllPatients(pageable);

        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Search patients by name")
    void searchPatientsByName_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Patient> page = new PageImpl<>(List.of(samplePatient), pageable, 1);
        when(patientRepository.findByNameContainingIgnoreCase(eq("John"), eq(pageable))).thenReturn(page);

        PageResponse<PatientResponse> response = patientService.searchPatientsByName("John", pageable);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getName()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Find patients with upcoming appointments")
    void getPatientsWithUpcomingAppointments_Success() {
        LocalDate date = LocalDate.now();
        when(patientRepository.findPatientsWithUpcomingAppointments(date)).thenReturn(List.of(samplePatient));

        List<PatientResponse> response = patientService.getPatientsWithUpcomingAppointments(date);

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getName()).isEqualTo("John Doe");
    }
}
