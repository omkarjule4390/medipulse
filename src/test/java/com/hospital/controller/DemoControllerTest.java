package com.hospital.controller;

import com.hospital.dto.demo.NPlusOneDemoResponse;
import com.hospital.service.DemoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DemoController.class)
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DemoService demoService;

    @Test
    @DisplayName("GET /api/demo/appointments/n-plus-one returns 200 OK")
    void demonstrateNPlusOne_ReturnsOk() throws Exception {
        NPlusOneDemoResponse response = NPlusOneDemoResponse.builder()
                .approach("Naive Lazy Loading (N+1 Query Problem)")
                .explanation("Demonstrates query count explosion")
                .queryCount(21L)
                .executionTimeMs(45L)
                .appointmentsCount(10)
                .sampleData(List.of())
                .build();

        when(demoService.demonstrateNPlusOneProblem()).thenReturn(response);

        mockMvc.perform(get("/api/demo/appointments/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.approach").value("Naive Lazy Loading (N+1 Query Problem)"))
                .andExpect(jsonPath("$.data.queryCount").value(21));
    }

    @Test
    @DisplayName("GET /api/demo/appointments/optimized returns 200 OK")
    void demonstrateOptimized_ReturnsOk() throws Exception {
        NPlusOneDemoResponse response = NPlusOneDemoResponse.builder()
                .approach("Optimized JPQL JOIN FETCH")
                .explanation("Single optimized SQL query executed")
                .queryCount(1L)
                .executionTimeMs(12L)
                .appointmentsCount(10)
                .sampleData(List.of())
                .build();

        when(demoService.demonstrateOptimizedFetchJoin()).thenReturn(response);

        mockMvc.perform(get("/api/demo/appointments/optimized"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.approach").value("Optimized JPQL JOIN FETCH"))
                .andExpect(jsonPath("$.data.queryCount").value(1));
    }
}
