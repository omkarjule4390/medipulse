package com.hospital.service.impl;

import com.hospital.dto.appointment.AppointmentResponse;
import com.hospital.dto.demo.NPlusOneDemoResponse;
import com.hospital.entity.Appointment;
import com.hospital.mapper.AppointmentMapper;
import com.hospital.repository.AppointmentRepository;
import com.hospital.service.DemoService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DemoServiceImpl implements DemoService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;

    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public NPlusOneDemoResponse demonstrateNPlusOneProblem() {
        log.info("--- Starting Naive N+1 Problem Demonstration ---");

        SessionFactory sessionFactory = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class);
        Statistics statistics = sessionFactory.getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        long startTime = System.currentTimeMillis();

        // 1 initial query to fetch appointments
        List<Appointment> appointments = appointmentRepository.findAllNaive();
        log.info("Initial appointment list query executed. Loaded {} appointments.", appointments.size());

        List<AppointmentResponse> responseList = new ArrayList<>();
        // Trigger lazy loading for each appointment's doctor and patient (+ N queries each)
        for (Appointment appointment : appointments) {
            // Lazy load doctor proxy
            String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getName() : "N/A";
            // Lazy load patient proxy
            String patientName = appointment.getPatient() != null ? appointment.getPatient().getName() : "N/A";

            log.debug("Lazy accessed appointment id={}, doctor={}, patient={}",
                    appointment.getId(), doctorName, patientName);

            responseList.add(appointmentMapper.toResponse(appointment));
        }

        long executionTime = System.currentTimeMillis() - startTime;
        long totalQueries = statistics.getPrepareStatementCount();

        log.info("--- N+1 Demo Finished: Executed {} SQL queries in {} ms for {} appointments ---",
                totalQueries, executionTime, appointments.size());

        return NPlusOneDemoResponse.builder()
                .approach("Naive Lazy Loading (N+1 Query Problem)")
                .explanation("Loaded " + appointments.size() + " appointments with 1 initial query. " +
                        "Subsequently triggered separate SQL queries to lazily resolve uninitialized doctor and patient proxies, " +
                        "resulting in 1 + 2N query explosion.")
                .queryCount(totalQueries)
                .executionTimeMs(executionTime)
                .appointmentsCount(appointments.size())
                .sampleData(responseList.stream().limit(5).toList())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public NPlusOneDemoResponse demonstrateOptimizedFetchJoin() {
        log.info("--- Starting Optimized Fetch Join Demonstration ---");

        SessionFactory sessionFactory = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class);
        Statistics statistics = sessionFactory.getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        long startTime = System.currentTimeMillis();

        // Single query fetching appointments, doctor, and patient via JOIN FETCH
        List<Appointment> appointments = appointmentRepository.findAllWithDoctorAndPatient();
        log.info("Optimized JOIN FETCH query executed. Loaded {} appointments with eagerly joined associations.",
                appointments.size());

        List<AppointmentResponse> responseList = new ArrayList<>();
        for (Appointment appointment : appointments) {
            // Associations are already initialized - no additional queries executed
            responseList.add(appointmentMapper.toResponse(appointment));
        }

        long executionTime = System.currentTimeMillis() - startTime;
        long totalQueries = statistics.getPrepareStatementCount();

        log.info("--- Optimized Demo Finished: Executed {} SQL query in {} ms for {} appointments ---",
                totalQueries, executionTime, appointments.size());

        return NPlusOneDemoResponse.builder()
                .approach("Optimized JPQL JOIN FETCH")
                .explanation("Loaded all " + appointments.size() + " appointments along with their associated doctors " +
                        "and patients in a SINGLE optimized SQL query using 'JOIN FETCH a.doctor JOIN FETCH a.patient'. " +
                        "Zero additional queries generated.")
                .queryCount(totalQueries)
                .executionTimeMs(executionTime)
                .appointmentsCount(appointments.size())
                .sampleData(responseList.stream().limit(5).toList())
                .build();
    }
}
