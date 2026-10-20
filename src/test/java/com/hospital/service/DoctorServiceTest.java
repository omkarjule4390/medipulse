package com.hospital.service;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.entity.Doctor;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.DoctorMapper;
import com.hospital.repository.DoctorRepository;
import com.hospital.service.impl.DoctorServiceImpl;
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
class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @Spy
    private DoctorMapper doctorMapper = new DoctorMapper();

    @InjectMocks
    private DoctorServiceImpl doctorService;

    private Doctor sampleDoctor;
    private DoctorRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleDoctor = Doctor.builder()
                .id(1L)
                .name("Dr. Sarah Connor")
                .email("sarah.connor@hospital.com")
                .phone("+1-555-987-6543")
                .specialization("Cardiology")
                .experienceYears(12)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = DoctorRequest.builder()
                .name("Dr. Sarah Connor")
                .email("sarah.connor@hospital.com")
                .phone("+1-555-987-6543")
                .specialization("Cardiology")
                .experienceYears(12)
                .build();
    }

    @Test
    @DisplayName("Create doctor successfully when email is unique")
    void createDoctor_Success() {
        when(doctorRepository.existsByEmail("sarah.connor@hospital.com")).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(sampleDoctor);

        DoctorResponse response = doctorService.createDoctor(sampleRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getSpecialization()).isEqualTo("Cardiology");
        verify(doctorRepository).save(any(Doctor.class));
    }

    @Test
    @DisplayName("Create doctor throws DuplicateResourceException when email already exists")
    void createDoctor_DuplicateEmail_ThrowsException() {
        when(doctorRepository.existsByEmail("sarah.connor@hospital.com")).thenReturn(true);

        assertThatThrownBy(() -> doctorService.createDoctor(sampleRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Doctor already exists with email: sarah.connor@hospital.com");
    }

    @Test
    @DisplayName("Get doctor by ID successfully")
    void getDoctorById_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));

        DoctorResponse response = doctorService.getDoctorById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Dr. Sarah Connor");
    }

    @Test
    @DisplayName("Get doctor by ID throws ResourceNotFoundException when doctor does not exist")
    void getDoctorById_NotFound_ThrowsException() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> doctorService.getDoctorById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Doctor not found with id: 99");
    }

    @Test
    @DisplayName("Update doctor successfully")
    void updateDoctor_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor));
        when(doctorRepository.existsByEmailAndIdNot("sarah.connor@hospital.com", 1L)).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class))).thenReturn(sampleDoctor);

        DoctorResponse response = doctorService.updateDoctor(1L, sampleRequest);

        assertThat(response).isNotNull();
        verify(doctorRepository).save(sampleDoctor);
    }

    @Test
    @DisplayName("Delete doctor successfully when doctor exists")
    void deleteDoctor_Success() {
        when(doctorRepository.existsById(1L)).thenReturn(true);

        doctorService.deleteDoctor(1L);

        verify(doctorRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Delete doctor throws ResourceNotFoundException when doctor does not exist")
    void deleteDoctor_NotFound_ThrowsException() {
        when(doctorRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> doctorService.deleteDoctor(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Doctor not found with id: 99");
    }

    @Test
    @DisplayName("Search doctors by specialization")
    void searchDoctorsBySpecialization_Success() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Doctor> page = new PageImpl<>(List.of(sampleDoctor), pageable, 1);
        when(doctorRepository.findBySpecializationContainingIgnoreCase(eq("Cardio"), eq(pageable))).thenReturn(page);

        PageResponse<DoctorResponse> response = doctorService.searchDoctorsBySpecialization("Cardio", pageable);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getSpecialization()).isEqualTo("Cardiology");
    }

    @Test
    @DisplayName("Find doctors by exact specialization using JPQL")
    void getDoctorsBySpecialization_Success() {
        when(doctorRepository.findBySpecialization("Cardiology")).thenReturn(List.of(sampleDoctor));

        List<DoctorResponse> response = doctorService.getDoctorsBySpecialization("Cardiology");

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getName()).isEqualTo("Dr. Sarah Connor");
    }
}
