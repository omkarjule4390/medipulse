package com.hospital.controller;

import com.hospital.dto.common.ApiResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.exception.BusinessException;
import com.hospital.service.PatientService;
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
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@Tag(name = "Patients", description = "Patient management, search, and retrieval endpoints")
public class PatientController {

    private final PatientService patientService;

    @Operation(summary = "Create a new patient", description = "Registers a new patient with required demographic details.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Patient successfully created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Patient email already exists", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<ApiResponse<PatientResponse>> createPatient(
            @Valid @RequestBody PatientRequest request) {
        log.info("REST request to create patient with email: {}", request.getEmail());
        PatientResponse response = patientService.createPatient(request);
        return new ResponseEntity<>(ApiResponse.success("Patient created successfully", response), HttpStatus.CREATED);
    }

    @Operation(summary = "Get paginated patients", description = "Retrieves a paginated and sorted list of all patients.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PatientResponse>>> getAllPatients(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)") @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort property and direction (e.g. name,asc or createdAt,desc)")
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_PATIENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<PatientResponse> response = patientService.getAllPatients(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get patient by ID", description = "Retrieves a single patient record by their unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> getPatientById(
            @Parameter(description = "Patient ID") @PathVariable Long id) {
        log.info("REST request to fetch patient ID: {}", id);
        PatientResponse response = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update patient by ID", description = "Updates demographic information for an existing patient.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PatientResponse>> updatePatient(
            @Parameter(description = "Patient ID") @PathVariable Long id,
            @Valid @RequestBody PatientRequest request) {
        log.info("REST request to update patient ID: {}", id);
        PatientResponse response = patientService.updatePatient(id, request);
        return ResponseEntity.ok(ApiResponse.success("Patient updated successfully", response));
    }

    @Operation(summary = "Delete patient by ID", description = "Deletes a patient record by their unique ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePatient(
            @Parameter(description = "Patient ID") @PathVariable Long id) {
        log.info("REST request to delete patient ID: {}", id);
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search patients", description = "Search patients by name or email (case-insensitive partial match).")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<PatientResponse>>> searchPatients(
            @Parameter(description = "Name search query") @RequestParam(required = false) String name,
            @Parameter(description = "Email search query") @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "name,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_PATIENT_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<PatientResponse> response;
        if (email != null && !email.isBlank()) {
            response = patientService.searchPatientsByEmail(email.trim(), pageable);
        } else if (name != null && !name.isBlank()) {
            response = patientService.searchPatientsByName(name.trim(), pageable);
        } else {
            throw new BusinessException("At least one search parameter ('name' or 'email') must be provided.");
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Find patients with upcoming appointments", description = "Custom JPQL query fetching patients who have scheduled future appointments.")
    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<PatientResponse>>> getPatientsWithUpcomingAppointments(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate) {
        List<PatientResponse> response = patientService.getPatientsWithUpcomingAppointments(fromDate);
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
