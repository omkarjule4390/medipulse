package com.hospital.controller;

import com.hospital.dto.common.ApiResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.exception.BusinessException;
import com.hospital.service.DoctorService;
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

import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor management, search, and specialization endpoints")
public class DoctorController {

    private final DoctorService doctorService;

    @Operation(summary = "Create a new doctor", description = "Registers a new doctor with specialization and experience details.")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Doctor successfully created")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Doctor email already exists", content = @Content(schema = @Schema(implementation = com.hospital.exception.ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<ApiResponse<DoctorResponse>> createDoctor(
            @Valid @RequestBody DoctorRequest request) {
        log.info("REST request to create doctor with email: {}", request.getEmail());
        DoctorResponse response = doctorService.createDoctor(request);
        return new ResponseEntity<>(ApiResponse.success("Doctor created successfully", response), HttpStatus.CREATED);
    }

    @Operation(summary = "Get paginated doctors", description = "Retrieves a paginated and sorted list of all doctors.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> getAllDoctors(
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size (1-100)") @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @Parameter(description = "Sort property and direction (e.g. name,desc or experienceYears,desc)")
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_DOCTOR_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<DoctorResponse> response = doctorService.getAllDoctors(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Get doctor by ID", description = "Retrieves a single doctor record by their unique ID.")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorResponse>> getDoctorById(
            @Parameter(description = "Doctor ID") @PathVariable Long id) {
        log.info("REST request to fetch doctor ID: {}", id);
        DoctorResponse response = doctorService.getDoctorById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Update doctor by ID", description = "Updates details for an existing doctor.")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DoctorResponse>> updateDoctor(
            @Parameter(description = "Doctor ID") @PathVariable Long id,
            @Valid @RequestBody DoctorRequest request) {
        log.info("REST request to update doctor ID: {}", id);
        DoctorResponse response = doctorService.updateDoctor(id, request);
        return ResponseEntity.ok(ApiResponse.success("Doctor updated successfully", response));
    }

    @Operation(summary = "Delete doctor by ID", description = "Deletes a doctor record by their unique ID.")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(
            @Parameter(description = "Doctor ID") @PathVariable Long id) {
        log.info("REST request to delete doctor ID: {}", id);
        doctorService.deleteDoctor(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search doctors", description = "Search doctors by name or specialization (case-insensitive partial match).")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<DoctorResponse>>> searchDoctors(
            @Parameter(description = "Name search query") @RequestParam(required = false) String name,
            @Parameter(description = "Specialization search query") @RequestParam(required = false) String specialization,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "name,asc") String[] sort) {

        Sort sortOrder = parseSort(sort);
        SortValidator.validate(sortOrder, SortValidator.ALLOWED_DOCTOR_SORT_FIELDS);
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponse<DoctorResponse> response;
        if (specialization != null && !specialization.isBlank()) {
            response = doctorService.searchDoctorsBySpecialization(specialization.trim(), pageable);
        } else if (name != null && !name.isBlank()) {
            response = doctorService.searchDoctorsByName(name.trim(), pageable);
        } else {
            throw new BusinessException("At least one search parameter ('name' or 'specialization') must be provided.");
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(summary = "Find doctors by exact specialization", description = "Custom JPQL query fetching doctors with exact specialization.")
    @GetMapping("/specialization/{specialization}")
    public ResponseEntity<ApiResponse<List<DoctorResponse>>> getDoctorsBySpecialization(
            @Parameter(description = "Specialization name") @PathVariable String specialization) {
        List<DoctorResponse> response = doctorService.getDoctorsBySpecialization(specialization.trim());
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
