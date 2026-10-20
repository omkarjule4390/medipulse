package com.hospital.service;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.entity.enums.AppointmentStatus;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    AppointmentResponse createAppointment(AppointmentRequest request);

    PageResponse<AppointmentResponse> getAllAppointments(Pageable pageable);

    AppointmentResponse getAppointmentById(Long id);

    AppointmentResponse updateAppointment(Long id, AppointmentRequest request);

    void deleteAppointment(Long id);

    PageResponse<AppointmentResponse> getAppointmentsByDoctor(Long doctorId, Pageable pageable);

    PageResponse<AppointmentResponse> getAppointmentsByPatient(Long patientId, Pageable pageable);

    PageResponse<AppointmentResponse> getAppointmentsByStatus(AppointmentStatus status, Pageable pageable);

    PageResponse<AppointmentResponse> filterAppointments(
            Long doctorId,
            Long patientId,
            AppointmentStatus status,
            LocalDate date,
            Pageable pageable);

    List<AppointmentResponse> getUpcomingAppointmentsByDoctor(Long doctorId, LocalDate fromDate);
}
