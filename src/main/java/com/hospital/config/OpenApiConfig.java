package com.hospital.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hospitalManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hospital Management System REST API")
                        .description("Production-ready Hospital Management System demonstrating Spring Boot 3, Hibernate JPA, " +
                                "PostgreSQL, Flyway migrations, N+1 query optimization, and transaction management.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Hospital Healthcare Engineering")
                                .email("engineering@hospital.example.com")
                                .url("https://hospital.example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                ))
                .tags(List.of(
                        new Tag().name("Patients").description("APIs for managing patient profiles, searching, and records"),
                        new Tag().name("Doctors").description("APIs for managing doctors, specializations, and availability"),
                        new Tag().name("Appointments").description("APIs for scheduling, filtering, and managing appointments"),
                        new Tag().name("N+1 Demo").description("Demonstration of the N+1 query problem and Fetch Join optimization"),
                        new Tag().name("Health").description("Application health check endpoint")
                ));
    }
}
