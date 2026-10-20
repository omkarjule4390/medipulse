package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.appointment.AppointmentRequest;
import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.common.PageResponse;
import com.hospital.entity.enums.AppointmentStatus;
import com.hospital.exception.GlobalExceptionHandler;
import com.hospital.service.AppointmentService;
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
import java.time.LocalTime;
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

@WebMvcTest(AppointmentController.class)
@Import(GlobalExceptionHandler.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AppointmentService appointmentService;

    private AppointmentResponse sampleResponse;
    private AppointmentRequest sampleRequest;

    @BeforeEach
    void setUp() {
        LocalDate futureDate = LocalDate.now().plusDays(3);
        LocalTime time = LocalTime.of(14, 0);

        sampleResponse = AppointmentResponse.builder()
                .id(1L)
                .doctorId(1L)
                .doctorName("Dr. Sarah Connor")
                .doctorSpecialization("Cardiology")
                .patientId(1L)
                .patientName("John Doe")
                .patientEmail("john.doe@example.com")
                .patientPhone("+1-555-123-4567")
                .appointmentDate(futureDate)
                .appointmentTime(time)
                .reason("Cardiovascular Checkup")
                .status(AppointmentStatus.SCHEDULED)
                .notes("Standard Consultation")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = AppointmentRequest.builder()
                .doctorId(1L)
                .patientId(1L)
                .appointmentDate(futureDate)
                .appointmentTime(time)
                .reason("Cardiovascular Checkup")
                .status(AppointmentStatus.SCHEDULED)
                .notes("Standard Consultation")
                .build();
    }

    @Test
    @DisplayName("POST /api/appointments returns 201 Created")
    void createAppointment_Valid_ReturnsCreated() throws Exception {
        when(appointmentService.createAppointment(any(AppointmentRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L))
                .andExpect(jsonPath("$.data.doctorName").value("Dr. Sarah Connor"))
                .andExpect(jsonPath("$.data.patientName").value("John Doe"))
                .andExpect(jsonPath("$.data.status").value("SCHEDULED"));
    }

    @Test
    @DisplayName("GET /api/appointments returns 200 OK with paginated list")
    void getAllAppointments_ReturnsOk() throws Exception {
        PageResponse<AppointmentResponse> pageResponse = PageResponse.<AppointmentResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(appointmentService.getAllAppointments(any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/appointments?page=0&size=10&sort=appointmentDate,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].reason").value("Cardiovascular Checkup"));
    }

    @Test
    @DisplayName("GET /api/appointments/{id} returns 200 OK")
    void getAppointmentById_ReturnsOk() throws Exception {
        when(appointmentService.getAppointmentById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/appointments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("PUT /api/appointments/{id} returns 200 OK")
    void updateAppointment_ReturnsOk() throws Exception {
        when(appointmentService.updateAppointment(eq(1L), any(AppointmentRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/appointments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.doctorName").value("Dr. Sarah Connor"));
    }

    @Test
    @DisplayName("DELETE /api/appointments/{id} returns 204 No Content")
    void deleteAppointment_ReturnsNoContent() throws Exception {
        doNothing().when(appointmentService).deleteAppointment(1L);

        mockMvc.perform(delete("/api/appointments/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/appointments/filter returns 200 OK with filtered results")
    void filterAppointments_ReturnsOk() throws Exception {
        PageResponse<AppointmentResponse> pageResponse = PageResponse.<AppointmentResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(appointmentService.filterAppointments(any(), any(), any(), any(), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/appointments/filter?doctorId=1&status=SCHEDULED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].status").value("SCHEDULED"));
    }

    @Test
    @DisplayName("GET /api/appointments/search?status=SCHEDULED returns 200 OK")
    void searchAppointments_ByStatus_ReturnsOk() throws Exception {
        PageResponse<AppointmentResponse> pageResponse = PageResponse.<AppointmentResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .build();

        when(appointmentService.getAppointmentsByStatus(eq(AppointmentStatus.SCHEDULED), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/appointments/search?status=SCHEDULED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].status").value("SCHEDULED"));
    }
}
