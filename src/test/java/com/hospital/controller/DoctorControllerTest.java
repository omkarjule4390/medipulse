package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.common.PageResponse;
import com.hospital.dto.doctor.DoctorRequest;
import com.hospital.dto.doctor.DoctorResponse;
import com.hospital.exception.GlobalExceptionHandler;
import com.hospital.service.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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

@WebMvcTest(DoctorController.class)
@Import(GlobalExceptionHandler.class)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DoctorService doctorService;

    private DoctorResponse sampleResponse;
    private DoctorRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = DoctorResponse.builder()
                .id(1L)
                .name("Dr. Sarah Connor")
                .email("sarah.connor@hospital.com")
                .phone("+1-555-987-6543")
                .specialization("Cardiology")
                .experienceYears(12)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = DoctorRequest.builder()
                .name("Dr. Sarah Connor")
                .email("sarah.connor@hospital.com")
                .phone("+1-555-987-6543")
                .specialization("Cardiology")
                .experienceYears(12)
                .build();
    }

    @Test
    @DisplayName("POST /api/doctors returns 201 Created")
    void createDoctor_Valid_ReturnsCreated() throws Exception {
        when(doctorService.createDoctor(any(DoctorRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Dr. Sarah Connor"))
                .andExpect(jsonPath("$.data.specialization").value("Cardiology"));
    }

    @Test
    @DisplayName("GET /api/doctors returns 200 OK with paginated content")
    void getAllDoctors_ReturnsOk() throws Exception {
        PageResponse<DoctorResponse> pageResponse = PageResponse.<DoctorResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(doctorService.getAllDoctors(any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/doctors?page=0&size=10&sort=name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].name").value("Dr. Sarah Connor"));
    }

    @Test
    @DisplayName("GET /api/doctors/{id} returns 200 OK")
    void getDoctorById_ReturnsOk() throws Exception {
        when(doctorService.getDoctorById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/doctors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("PUT /api/doctors/{id} returns 200 OK")
    void updateDoctor_ReturnsOk() throws Exception {
        when(doctorService.updateDoctor(eq(1L), any(DoctorRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/doctors/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.specialization").value("Cardiology"));
    }

    @Test
    @DisplayName("DELETE /api/doctors/{id} returns 204 No Content")
    void deleteDoctor_ReturnsNoContent() throws Exception {
        doNothing().when(doctorService).deleteDoctor(1L);

        mockMvc.perform(delete("/api/doctors/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/doctors/search?specialization=Cardio returns 200 OK")
    void searchDoctors_BySpecialization_ReturnsOk() throws Exception {
        PageResponse<DoctorResponse> pageResponse = PageResponse.<DoctorResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(doctorService.searchDoctorsBySpecialization(eq("Cardio"), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/doctors/search?specialization=Cardio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].specialization").value("Cardiology"));
    }
}
