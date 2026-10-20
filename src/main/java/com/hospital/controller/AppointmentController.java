package com.hospital.controller;

import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.common.ApiResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.service.AppointmentService;
import com.hospital.util.SortValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Appointment scheduling, filtering, and lifecycle management endpoints")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @Operation(summary = "Schedule a new appointment", description = "Creates a new appointment adhering to doctor/patient scheduling conflict validations.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Appointment successfully scheduled")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Business validation or past date error", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Doctor or Patient not found", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<ApiResponse<AppointmentResponse>> createAppointment(
            @Valid @RequestBody AppointmentRequest request) {
        log.info("REST request to schedule appointment for patient ID: {} with doctor ID: {}",
                request.getPatientId(), request.getDoctorId());
        AppointmentResponse response = appointmentService.createAppointment(request);
        return new ResponseEntity<>(ApiResponse.success("Appointment scheduled successfully", response), HttpStatus.CREATED);
    }

    @Operation(summary = "Get paginated appointments", description = "Retrieves a paginated and sorted list of all appointments.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getAllAppointments(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)") @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort property and direction (e.g. appointmentDate,asc)")
            @RequestParam(defaultValue = "appointmentDate,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_APPOINTMENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<AppointmentResponse> response = appointmentService.getAllAppointments(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get appointment by ID", description = "Retrieves a single appointment record by its unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointmentById(
            @Parameter(description = "Appointment ID") @PathVariable Long id) {
        log.info("REST request to fetch appointment ID: {}", id);
        AppointmentResponse response = appointmentService.getAppointmentById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update appointment by ID", description = "Updates date, time, reason, or status with strict business rule checks.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointment(
            @Parameter(description = "Appointment ID") @PathVariable Long id,
            @Valid @RequestBody AppointmentRequest request) {
        log.info("REST request to update appointment ID: {}", id);
        AppointmentResponse response = appointmentService.updateAppointment(id, request);
        return ResponseEntity.ok(ApiResponse.success("Appointment updated successfully", response));
    }

    @Operation(summary = "Delete appointment by ID", description = "Deletes an appointment record by its unique ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(
            @Parameter(description = "Appointment ID") @PathVariable Long id) {
        log.info("REST request to delete appointment ID: {}", id);
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search appointments by status", description = "Finds appointments by their status (SCHEDULED, COMPLETED, CANCELLED, NO_SHOW).")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> searchAppointments(
            @Parameter(description = "Appointment status") @RequestParam AppointmentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appointmentDate,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_APPOINTMENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<AppointmentResponse> response = appointmentService.getAppointmentsByStatus(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Filter appointments dynamically", description = "Multi-parameter filtering by doctorId, patientId, status, and date using JPA Specifications.")
    @GetMapping("/filter")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> filterAppointments(
            @Parameter(description = "Filter by Doctor ID") @RequestParam(required = false) Long doctorId,
            @Parameter(description = "Filter by Patient ID") @RequestParam(required = false) Long patientId,
            @Parameter(description = "Filter by Appointment Status") @RequestParam(required = false) AppointmentStatus status,
            @Parameter(description = "Filter by Appointment Date (YYYY-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appointmentDate,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_APPOINTMENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<AppointmentResponse> response = appointmentService.filterAppointments(
                doctorId, patientId, status, date, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get appointments for a doctor", description = "Retrieves paginated appointments for a specific doctor.")
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getAppointmentsByDoctor(
            @Parameter(description = "Doctor ID") @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appointmentDate,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_APPOINTMENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<AppointmentResponse> response = appointmentService.getAppointmentsByDoctor(doctorId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get appointments for a patient", description = "Retrieves paginated appointments for a specific patient.")
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getAppointmentsByPatient(
            @Parameter(description = "Patient ID") @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "appointmentDate,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_APPOINTMENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<AppointmentResponse> response = appointmentService.getAppointmentsByPatient(patientId, pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get upcoming appointments for a doctor", description = "Custom JPQL query fetching upcoming scheduled appointments for a doctor.")
    @GetMapping("/doctor/{doctorId}/upcoming")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getUpcomingAppointmentsByDoctor(
            @Parameter(description = "Doctor ID") @PathVariable Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate) {
        List<AppointmentResponse> response = appointmentService.getUpcomingAppointmentsByDoctor(doctorId, fromDate);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    private Sort parseSort(String[] sort) {
        if (sort == null || sort.length == 0) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        if (sort.length == 2 && ("asc".equalsIgnoreCase(sort[1]) || "desc".equalsIgnoreCase(sort[1]))) {
            return Sort.by(Sort.Direction.fromString(sort[1]), sort[0]);
        }
        String property = sort[0];
        String direction = "asc";
        if (property.contains(",")) {
            String[] parts = property.split(",");
            property = parts[0];
            if (parts.length > 1) {
                direction = parts[1];
            }
        }
        return Sort.by(Sort.Direction.fromString(direction), property);
    }
}
