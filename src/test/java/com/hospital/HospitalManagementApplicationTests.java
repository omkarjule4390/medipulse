package com.hospital;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class HospitalManagementApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that Spring application context loads successfully with Flyway migrations & H2
    }
}
