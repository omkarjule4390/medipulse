package com.hospital.dto.doctor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Response representation of a doctor")
public class DoctorResponse {

    @Schema(example = "1")
    private Long id;

    @Schema(example = "Dr. Sarah Connor")
    private String name;

    @Schema(example = "sarah.connor@hospital.com")
    private String email;

    @Schema(example = "+1-555-987-6543")
    private String phone;

    @Schema(example = "Cardiology")
    private String specialization;

    @Schema(example = "12")
    private Integer experienceYears;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime createdAt;

    @Schema(example = "2026-09-20T10:00:00")
    private LocalDateTime updatedAt;
}
