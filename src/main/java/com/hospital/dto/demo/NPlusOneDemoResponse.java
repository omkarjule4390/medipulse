package com.hospital.dto.demo;

import com.hospital.dto.appointment.AppointmentResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Demonstration response highlighting N+1 problem vs Fetch Join optimization")
public class NPlusOneDemoResponse {

    @Schema(example = "Naive Approach (N+1 Query Problem)")
    private String approach;

    @Schema(example = "Loads appointments in 1 query, then triggers lazy queries for each doctor and patient proxy.")
    private String explanation;

    @Schema(example = "21", description = "Total database SQL queries executed during the transaction")
    private long queryCount;

    @Schema(example = "35", description = "Execution time in milliseconds")
    private long executionTimeMs;

    @Schema(example = "10", description = "Total number of appointments retrieved")
    private int appointmentsCount;

    private List<AppointmentResponse> sampleData;
}
