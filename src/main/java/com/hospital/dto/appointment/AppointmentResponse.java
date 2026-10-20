package com.hospital.dto.appointment;

import com.hospital.entity.enums.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response representation of an appointment")
public class AppointmentResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "1")
    private Long doctorId;

    @Schema(example = "Dr. Sarah Connor")
    private String doctorName;

    @Schema(example = "Cardiology")
    private String doctorSpecialization;

    @Schema(example = "1")
    private Long patientId;

    @Schema(example = "John Doe")
    private String patientName;

    @Schema(example = "john.doe@example.com")
    private String patientEmail;

    @Schema(example = "+1-555-123-4567")
    private String patientPhone;

    @Schema(example = "2026-09-25")
    private LocalDate appointmentDate;

    @Schema(example = "10:30:00")
    private LocalTime appointmentTime;

    @Schema(example = "General Cardiovascular Checkup")
    private String reason;

    @Schema(example = "SCHEDULED")
    private AppointmentStatus status;

    @Schema(example = "Patient requested morning slot")
    private String notes;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime createdAt;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime updatedAt;
}
