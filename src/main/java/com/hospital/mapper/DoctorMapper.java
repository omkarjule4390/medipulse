package com.hospital.mapper;

import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.entity.Doctor;
import org.springframework.stereotype.Component;

@Component
public class DoctorMapper {

    public Doctor toEntity(DoctorRequest request) {
        if (request == null) {
            return null;
        }
        return Doctor.builder()
                .name(request.getName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .specialization(request.getSpecialization().trim())
                .experienceYears(request.getExperienceYears())
                .build();
    }

    public DoctorResponse toResponse(Doctor entity) {
        if (entity == null) {
            return null;
        }
        return DoctorResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .specialization(entity.getSpecialization())
                .experienceYears(entity.getExperienceYears())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public void updateEntityFromRequest(DoctorRequest request, Doctor entity) {
        if (request == null || entity == null) {
            return;
        }
        entity.setName(request.getName().trim());
        entity.setEmail(request.getEmail().trim().toLowerCase());
        entity.setPhone(request.getPhone().trim());
        entity.setSpecialization(request.getSpecialization().trim());
        entity.setExperienceYears(request.getExperienceYears());
    }
}
