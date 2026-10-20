package com.hospital.service.impl;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.BusinessException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.service.AppointmentService;
import com.hospital.specification.AppointmentSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentMapper appointmentMapper;

    @Override
    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest request) {
        log.info("Creating appointment for patient ID: {} with doctor ID: {} on {} at {}",
                request.getPatientId(), request.getDoctorId(), request.getAppointmentDate(), request.getAppointmentTime());

        validateAppointmentDateTimeInFuture(request.getAppointmentDate(), request.getAppointmentTime());

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + request.getDoctorId()));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + request.getPatientId()));

        // Check for doctor scheduling conflicts (excluding CANCELLED appointments)
        if (appointmentRepository.existsDoctorConflict(
                doctor.getId(), request.getAppointmentDate(), request.getAppointmentTime(), null)) {
            throw new BusinessException(String.format(
                    "Doctor %s already has an active appointment scheduled on %s at %s",
                    doctor.getName(), request.getAppointmentDate(), request.getAppointmentTime()));
        }

        // Check for patient scheduling conflicts (excluding CANCELLED appointments)
        if (appointmentRepository.existsPatientConflict(
                patient.getId(), request.getAppointmentDate(), request.getAppointmentTime(), null)) {
            throw new BusinessException(String.format(
                    "Patient %s already has an active appointment scheduled on %s at %s",
                    patient.getName(), request.getAppointmentDate(), request.getAppointmentTime()));
        }

        Appointment appointment = appointmentMapper.toEntity(request, doctor, patient);
        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created successfully with id: {}", savedAppointment.getId());
        return appointmentMapper.toResponse(savedAppointment);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getAllAppointments(Pageable pageable) {
        log.debug("Fetching appointments page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());
        Page<AppointmentResponse> page = appointmentRepository.findAll(pageable)
                .map(appointmentMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(Long id) {
        log.debug("Fetching appointment by id: {}", id);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return appointmentMapper.toResponse(appointment);
    }

    @Override
    @Transactional
    public AppointmentResponse updateAppointment(Long id, AppointmentRequest request) {
        log.info("Updating appointment id: {}", id);
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + request.getDoctorId()));

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with id: " + request.getPatientId()));

        AppointmentStatus currentStatus = appointment.getStatus();
        AppointmentStatus targetStatus = request.getStatus() != null ? request.getStatus() : currentStatus;

        validateStatusTransitions(currentStatus, targetStatus, appointment, request);

        // Check scheduling conflicts if date, time, or doctor changed
        boolean scheduleChanged = !appointment.getAppointmentDate().equals(request.getAppointmentDate())
                || !appointment.getAppointmentTime().equals(request.getAppointmentTime())
                || !appointment.getDoctor().getId().equals(request.getDoctorId());

        if (scheduleChanged && targetStatus != AppointmentStatus.CANCELLED) {
            if (appointmentRepository.existsDoctorConflict(
                    doctor.getId(), request.getAppointmentDate(), request.getAppointmentTime(), id)) {
                throw new BusinessException(String.format(
                        "Doctor %s already has an active appointment scheduled on %s at %s",
                        doctor.getName(), request.getAppointmentDate(), request.getAppointmentTime()));
            }

            if (appointmentRepository.existsPatientConflict(
                    patient.getId(), request.getAppointmentDate(), request.getAppointmentTime(), id)) {
                throw new BusinessException(String.format(
                        "Patient %s already has an active appointment scheduled on %s at %s",
                        patient.getName(), request.getAppointmentDate(), request.getAppointmentTime()));
            }
        }

        appointmentMapper.updateEntityFromRequest(request, appointment, doctor, patient);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment updated successfully with id: {}", updatedAppointment.getId());
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    @Transactional
    public void deleteAppointment(Long id) {
        log.info("Deleting appointment id: {}", id);
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
        log.info("Appointment deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getAppointmentsByDoctor(Long doctorId, Pageable pageable) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + doctorId);
        }
        Page<AppointmentResponse> page = appointmentRepository.findByDoctorId(doctorId, pageable)
                .map(appointmentMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getAppointmentsByPatient(Long patientId, Pageable pageable) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with id: " + patientId);
        }
        Page<AppointmentResponse> page = appointmentRepository.findByPatientId(patientId, pageable)
                .map(appointmentMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getAppointmentsByStatus(AppointmentStatus status, Pageable pageable) {
        Page<AppointmentResponse> page = appointmentRepository.findByStatus(status, pageable)
                .map(appointmentMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> filterAppointments(
            Long doctorId,
            Long patientId,
            AppointmentStatus status,
            LocalDate date,
            Pageable pageable) {
        log.debug("Filtering appointments: doctorId={}, patientId={}, status={}, date={}",
                doctorId, patientId, status, date);

        Specification<Appointment> spec = AppointmentSpecification.filterBy(doctorId, patientId, status, date);
        Page<AppointmentResponse> page = appointmentRepository.findAll(spec, pageable)
                .map(appointmentMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getUpcomingAppointmentsByDoctor(Long doctorId, LocalDate fromDate) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + doctorId);
        }
        LocalDate searchDate = fromDate != null ? fromDate : LocalDate.now();
        return appointmentRepository.findUpcomingAppointmentsByDoctor(doctorId, searchDate).stream()
                .map(appointmentMapper::toResponse)
                .toList();
    }

    private void validateAppointmentDateTimeInFuture(LocalDate date, java.time.LocalTime time) {
        LocalDateTime appointmentDateTime = LocalDateTime.of(date, time);
        if (appointmentDateTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Appointment date and time cannot be scheduled in the past: " + appointmentDateTime);
        }
    }

    private void validateStatusTransitions(
            AppointmentStatus current,
            AppointmentStatus target,
            Appointment existing,
            AppointmentRequest request) {

        // Rule 7: Cancelled appointments cannot be marked completed directly
        if (current == AppointmentStatus.CANCELLED && target == AppointmentStatus.COMPLETED) {
            throw new BusinessException("Cancelled appointments cannot be marked as COMPLETED directly. Please reschedule the appointment.");
        }

        // Rule 8: Completed appointments should not be casually rescheduled
        if (current == AppointmentStatus.COMPLETED) {
            boolean dateChanged = !existing.getAppointmentDate().equals(request.getAppointmentDate());
            boolean timeChanged = !existing.getAppointmentTime().equals(request.getAppointmentTime());
            if (dateChanged || timeChanged) {
                throw new BusinessException("Completed appointments cannot be rescheduled.");
            }
            if (target == AppointmentStatus.SCHEDULED) {
                throw new BusinessException("Completed appointments cannot be reverted back to SCHEDULED status.");
            }
        }
    }
}
