package com.hospital.mapper;

import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.entity.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {

    public Patient toEntity(PatientRequest request) {
        if (request == null) {
            return null;
        }
        return Patient.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .address(request.getAddress() != null ? request.getAddress().trim() : null)
                .build();
    }

    public PatientResponse toResponse(Patient entity) {
        if (entity == null) {
            return null;
        }
        return PatientResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .dateOfBirth(entity.getDateOfBirth())
                .gender(entity.getGender())
                .address(entity.getAddress())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public void updateEntityFromRequest(PatientRequest request, Patient entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setName(request.getName().trim());
        entity.setEmail(request.getEmail().trim().toLowerCase());
        entity.setPhone(request.getPhone().trim());
        entity.setDateOfBirth(request.getDateOfBirth());
        entity.setGender(request.getGender());
        entity.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
    }
}
