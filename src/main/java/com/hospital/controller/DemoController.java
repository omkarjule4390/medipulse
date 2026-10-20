package com.hospital.controller;

import com.hospital.dto.common.ApiResponse;
import com.hospital.dto.demo.NPlusOneDemoResponse;
import com.hospital.service.DemoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
@Tag(name = "N+1 Demo", description = "Endpoints demonstrating Hibernate N+1 query problem vs Fetch Join optimization")
public class DemoController {

    private final DemoService demoService;

    @Operation(
            summary = "Demonstrate N+1 Query Problem",
            description = "Executes naive lazy loading for appointments and associations, demonstrating query count explosion (1 + 2N)."
    )
    @GetMapping("/appointments/n-plus-one")
    public ResponseEntity<ApiResponse<NPlusOneDemoResponse>> demonstrateNPlusOne() {
        log.info("REST request to demonstrate N+1 query problem");
        NPlusOneDemoResponse response = demoService.demonstrateNPlusOneProblem();
        return ResponseEntity.ok(ApiResponse.success("N+1 demonstration completed", response));
    }

    @Operation(
            summary = "Demonstrate Fetch Join Optimization",
            description = "Executes optimized JPQL 'JOIN FETCH' to retrieve appointments, doctor, and patient in a single SQL query."
    )
    @GetMapping("/appointments/optimized")
    public ResponseEntity<ApiResponse<NPlusOneDemoResponse>> demonstrateOptimized() {
        log.info("REST request to demonstrate Fetch Join query optimization");
        NPlusOneDemoResponse response = demoService.demonstrateOptimizedFetchJoin();
        return ResponseEntity.ok(ApiResponse.success("Fetch Join optimization demonstrated", response));
    }
}
