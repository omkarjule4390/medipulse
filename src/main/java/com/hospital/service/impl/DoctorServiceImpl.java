package com.hospital.service.impl;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.entity.Doctor;
import com.hospital.exception.DuplicateResourceException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.DoctorMapper;
import com.hospital.repository.DoctorRepository;
import com.hospital.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {

    private final DoctorRepository doctorRepository;
    private final DoctorMapper doctorMapper;

    @Override
    @Transactional
    public DoctorResponse createDoctor(DoctorRequest request) {
        log.info("Creating new doctor with email: {}", request.getEmail());
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (doctorRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Doctor already exists with email: " + normalizedEmail);
        }

        Doctor doctor = doctorMapper.toEntity(request);
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor created successfully with id: {}", savedDoctor.getId());
        return doctorMapper.toResponse(savedDoctor);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DoctorResponse> getAllDoctors(Pageable pageable) {
        log.debug("Fetching doctors page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<DoctorResponse> page = doctorRepository.findAll(pageable)
                .map(doctorMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public DoctorResponse getDoctorById(Long id) {
        log.debug("Fetching doctor by id: {}", id);
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
        return doctorMapper.toResponse(doctor);
    }

    @Override
    @Transactional
    public DoctorResponse updateDoctor(Long id, DoctorRequest request) {
        log.info("Updating doctor id: {}", id);
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (doctorRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("Another doctor already exists with email: " + normalizedEmail);
        }

        doctorMapper.updateEntityFromRequest(request, doctor);
        Doctor updatedDoctor = doctorRepository.save(doctor);
        log.info("Doctor updated successfully with id: {}", updatedDoctor.getId());
        return doctorMapper.toResponse(updatedDoctor);
    }

    @Override
    @Transactional
    public void deleteDoctor(Long id) {
        log.info("Deleting doctor id: {}", id);
        if (!doctorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + id);
        }
        doctorRepository.deleteById(id);
        log.info("Doctor deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DoctorResponse> searchDoctorsByName(String name, Pageable pageable) {
        log.debug("Searching doctors by name: {}", name);
        Page<DoctorResponse> page = doctorRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(doctorMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DoctorResponse> searchDoctorsBySpecialization(String specialization, Pageable pageable) {
        log.debug("Searching doctors by specialization: {}", specialization);
        Page<DoctorResponse> page = doctorRepository.findBySpecializationContainingIgnoreCase(specialization, pageable)
                .map(doctorMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DoctorResponse> getDoctorsBySpecialization(String specialization) {
        log.debug("Fetching doctors with exact specialization (case-insensitive): {}", specialization);
        return doctorRepository.findBySpecialization(specialization).stream()
                .map(doctorMapper::toResponse)
                .toList();
    }
}
