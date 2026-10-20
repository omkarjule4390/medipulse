package com.hospital.dto.patient;

import com.hospital.entity.enums.Gender;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request body for creating or updating a patient")
public class PatientRequest {

    @NotBlank(message = "Patient name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Schema(example = "John Doe", description = "Full name of the patient")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 150, message = "Email cannot exceed 150 characters")
    @Schema(example = "john.doe@example.com", description = "Unique email address")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+0-9\\-\\s()]{7,25}$", message = "Phone number format is invalid")
    @Schema(example = "+1-555-123-4567", description = "Contact phone number")
    private String phone;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @Schema(example = "1990-05-15", description = "Date of birth")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    @Schema(example = "MALE", allowableValues = {"MALE", "FEMALE", "OTHER"}, description = "Gender")
    private Gender gender;

    @Size(max = 255, message = "Address cannot exceed 255 characters")
    @Schema(example = "123 Main Street, New York, NY", description = "Residential address")
    private String address;
}
