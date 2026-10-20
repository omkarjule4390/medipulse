package com.hospital.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Hidden
@RestController
public class HomeController {

    @GetMapping(value = {"/", "/index.html"}, produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> index() throws IOException {
        // First check disk file in static resources
        Path staticFile = Path.of("src/main/resources/static/index.html");
        if (Files.exists(staticFile)) {
            return ResponseEntity.ok(Files.readString(staticFile, StandardCharsets.UTF_8));
        }

        // Fallback to classpath resource
        Resource resource = new ClassPathResource("static/index.html");
        if (resource.exists()) {
            return ResponseEntity.ok(new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        }

        return ResponseEntity.ok("<h2>MediPulse Hospital Management System is Active</h2>");
    }
}
