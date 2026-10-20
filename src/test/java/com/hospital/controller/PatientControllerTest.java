package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.common.PageResponse;
import com.hospital.dto.patient.PatientRequest;
import com.hospital.dto.patient.PatientResponse;
import com.hospital.entity.enums.Gender;
import com.hospital.exception.GlobalExceptionHandler;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@Import(GlobalExceptionHandler.class)
class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PatientService patientService;

    private PatientResponse sampleResponse;
    private PatientRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = PatientResponse.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("+1-555-123-4567")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .address("123 Main St, New York")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = PatientRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .phone("+1-555-123-4567")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .gender(Gender.MALE)
                .address("123 Main St, New York")
                .build();
    }

    @Test
    @DisplayName("POST /api/patients returns 201 Created when request is valid")
    void createPatient_Valid_ReturnsCreated() throws Exception {
        when(patientService.createPatient(any(PatientRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.name").value("John Doe"))
                .andExpect(jsonPath("$.data.email").value("john.doe@example.com"));
    }

    @Test
    @DisplayName("POST /api/patients returns 400 Bad Request with field errors when invalid")
    void createPatient_Invalid_ReturnsBadRequest() throws Exception {
        PatientRequest invalidRequest = PatientRequest.builder()
                .name("") // Blank name
                .email("not-an-email") // Invalid email
                .phone("") // Blank phone
                .build();

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    @DisplayName("GET /api/patients returns 200 OK with paginated list")
    void getAllPatients_ReturnsOk() throws Exception {
        PageResponse<PatientResponse> pageResponse = PageResponse.<PatientResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(patientService.getAllPatients(any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/patients?page=0&size=10&sort=name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("John Doe"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/patients with invalid sort field returns 400 Bad Request")
    void getAllPatients_InvalidSort_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/patients?sort=secretProperty,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BUSINESS_RULE_VIOLATION"));
    }

    @Test
    @DisplayName("GET /api/patients/{id} returns 200 OK when found")
    void getPatientById_Found_ReturnsOk() throws Exception {
        when(patientService.getPatientById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("GET /api/patients/{id} returns 404 Not Found when missing")
    void getPatientById_NotFound_ReturnsNotFound() throws Exception {
        when(patientService.getPatientById(99L)).thenThrow(new ResourceNotFoundException("Patient not found with id: 99"));

        mockMvc.perform(get("/api/patients/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found with id: 99"));
    }

    @Test
    @DisplayName("PUT /api/patients/{id} returns 200 OK when updated")
    void updatePatient_ReturnsOk() throws Exception {
        when(patientService.updatePatient(eq(1L), any(PatientRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/patients/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("John Doe"));
    }

    @Test
    @DisplayName("DELETE /api/patients/{id} returns 204 No Content")
    void deletePatient_ReturnsNoContent() throws Exception {
        doNothing().when(patientService).deletePatient(1L);

        mockMvc.perform(delete("/api/patients/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/patients/search returns 200 OK when searching by name")
    void searchPatients_ByName_ReturnsOk() throws Exception {
        PageResponse<PatientResponse> pageResponse = PageResponse.<PatientResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(patientService.searchPatientsByName(eq("John"), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/patients/search?name=John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("John Doe"));
    }
}
