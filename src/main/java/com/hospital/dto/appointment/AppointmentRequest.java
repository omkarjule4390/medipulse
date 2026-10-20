package com.hospital.dto.appointment;

import com.hospital.entity.enums.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating or updating an appointment")
public class AppointmentRequest {

    @NotNull(message = "Doctor ID is required")
    @Schema(example = "1", description = "ID of the doctor")
    private Long doctorId;

    @NotNull(message = "Patient ID is required")
    @Schema(example = "1", description = "ID of the patient")
    private Long patientId;

    @NotNull(message = "Appointment date is required")
    @Schema(example = "2026-09-25", description = "Date of appointment")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    @Schema(example = "10:30:00", description = "Time of appointment (HH:mm or HH:mm:ss)")
    private LocalTime appointmentTime;

    @NotBlank(message = "Reason for appointment is required")
    @Size(max = 255, message = "Reason cannot exceed 255 characters")
    @Schema(example = "General Cardiovascular Checkup", description = "Reason for consultation")
    private String reason;

    @Schema(example = "SCHEDULED", allowableValues = {"SCHEDULED", "COMPLETED", "CANCELLED", "NO_SHOW"}, description = "Appointment status (optional, defaults to SCHEDULED)")
    private AppointmentStatus status;

    @Schema(example = "Patient requested morning slot", description = "Additional notes")
    private String notes;
}
