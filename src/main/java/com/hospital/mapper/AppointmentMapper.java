package com.hospital.mapper;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public Appointment toEntity(AppointmentRequest request, Doctor doctor, Patient patient) {
        if (request == null) {
            return null;
        }
        return Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentDate(request.getAppointmentDate())
                .appointmentTime(request.getAppointmentTime())
                .reason(request.getReason().trim())
                .status(request.getStatus() != null ? request.getStatus() : AppointmentStatus.SCHEDULED)
                .notes(request.getNotes() != null ? request.getNotes().trim() : null)
                .build();
    }

    public AppointmentResponse toResponse(Appointment entity) {
        if (entity == null) {
            return null;
        }

        AppointmentResponse.AppointmentResponseBuilder builder = AppointmentResponse.builder()
                .id(entity.getId())
                .appointmentDate(entity.getAppointmentDate())
                .appointmentTime(entity.getAppointmentTime())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt());

        if (entity.getDoctor() != null) {
            builder.doctorId(entity.getDoctor().getId())
                    .doctorName(entity.getDoctor().getName())
                    .doctorSpecialization(entity.getDoctor().getSpecialization());
        }

        if (entity.getPatient() != null) {
            builder.patientId(entity.getPatient().getId())
                    .patientName(entity.getPatient().getName())
                    .patientEmail(entity.getPatient().getEmail())
                    .patientPhone(entity.getPatient().getPhone());
        }

        return builder.build();
    }

    public void updateEntityFromRequest(AppointmentRequest request, Appointment entity, Doctor doctor, Patient patient) {
        if (request == null || entity == null) {
            return;
        }
        entity.setDoctor(doctor);
        entity.setPatient(patient);
        entity.setAppointmentDate(request.getAppointmentDate());
        entity.setAppointmentTime(request.getAppointmentTime());
        entity.setReason(request.getReason().trim());
        if (request.getStatus() != null) {
            entity.setStatus(request.getStatus());
        }
        entity.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);
    }
}
