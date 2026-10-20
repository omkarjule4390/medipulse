package com.hospital.dto.patient;

import com.hospital.entity.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response representation of a patient")
public class PatientResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "John Doe")
    private String name;

    @Schema(example = "john.doe@example.com")
    private String email;

    @Schema(example = "+1-555-123-4567")
    private String phone;

    @Schema(example = "1990-05-15")
    private LocalDate dateOfBirth;

    @Schema(example = "MALE")
    private Gender gender;

    @Schema(example = "123 Main Street, New York, NY")
    private String address;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime createdAt;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime updatedAt;
}
