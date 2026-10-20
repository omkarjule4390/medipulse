package com.hospital.service;

import com.hospital.dto.common.PageResponse;
import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface PatientService {

    PatientResponse createPatient(PatientRequest request);

    PageResponse<PatientResponse> getAllPatients(Pageable pageable);

    PatientResponse getPatientById(Long id);

    PatientResponse updatePatient(Long id, PatientRequest request);

    void deletePatient(Long id);

    PageResponse<PatientResponse> searchPatientsByName(String name, Pageable pageable);

    PageResponse<PatientResponse> searchPatientsByEmail(String email, Pageable pageable);

    List<PatientResponse> getPatientsWithUpcomingAppointments(LocalDate fromDate);
}
