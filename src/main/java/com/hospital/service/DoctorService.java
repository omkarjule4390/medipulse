package com.hospital.service;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DoctorService {

    DoctorResponse createDoctor(DoctorRequest request);

    PageResponse<DoctorResponse> getAllDoctors(Pageable pageable);

    DoctorResponse getDoctorById(Long id);

    DoctorResponse updateDoctor(Long id, DoctorRequest request);

    void deleteDoctor(Long id);

    PageResponse<DoctorResponse> searchDoctorsByName(String name, Pageable pageable);

    PageResponse<DoctorResponse> searchDoctorsBySpecialization(String specialization, Pageable pageable);

    List<DoctorResponse> getDoctorsBySpecialization(String specialization);
}
