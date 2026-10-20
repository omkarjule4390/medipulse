package com.hospital.service.impl;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.entity.Patient;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.PatientMapper;
import com.hospital.repository.PatientRepository;
import com.hospital.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Override
    @Transactional
    public PatientResponse createPatient(PatientRequest request) {
        log.info("Creating new patient with email: {}", request.getEmail());
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (patientRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Patient already exists with email: " + normalizedEmail);
        }

        Patient patient = patientMapper.toEntity(request);
        Patient savedPatient = patientRepository.save(patient);
        log.info("Patient created successfully with id: {}", savedPatient.getId());
        return patientMapper.toResponse(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> getAllPatients(Pageable pageable) {
        log.debug("Fetching patients page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<PatientResponse> page = patientRepository.findAll(pageable)
                .map(patientMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long id) {
        log.debug("Fetching patient by id: {}", id);
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));
        return patientMapper.toResponse(patient);
    }

    @Override
    @Transactional
    public PatientResponse updatePatient(Long id, PatientRequest request) {
        log.info("Updating patient id: {}", id);
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (patientRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("Another patient already exists with email: " + normalizedEmail);
        }

        patientMapper.updateEntityFromRequest(request, patient);
        Patient updatedPatient = patientRepository.save(patient);
        log.info("Patient updated successfully with id: {}", updatedPatient.getId());
        return patientMapper.toResponse(updatedPatient);
    }

    @Override
    @Transactional
    public void deletePatient(Long id) {
        log.info("Deleting patient id: {}", id);
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Patient not found with id: " + id);
        }
        patientRepository.deleteById(id);
        log.info("Patient deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> searchPatientsByName(String name, Pageable pageable) {
        log.debug("Searching patients by name: {}", name);
        Page<PatientResponse> page = patientRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(patientMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> searchPatientsByEmail(String email, Pageable pageable) {
        log.debug("Searching patients by email: {}", email);
        Page<PatientResponse> page = patientRepository.findByEmailContainingIgnoreCase(email, pageable)
                .map(patientMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> getPatientsWithUpcomingAppointments(LocalDate fromDate) {
        LocalDate searchDate = fromDate != null ? fromDate : LocalDate.now();
        log.debug("Fetching patients with upcoming appointments from date: {}", searchDate);
        return patientRepository.findPatientsWithUpcomingAppointments(searchDate).stream()
                .map(patientMapper::toResponse)
                .toList();
    }
}
