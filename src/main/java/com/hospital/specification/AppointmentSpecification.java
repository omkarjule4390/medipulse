package com.hospital.specification;

import com.hospital.entity.Appointment;
import com.hospital.entity.enums.AppointmentStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentSpecification {

    private AppointmentSpecification() {
        // Utility class
    }

    public static Specification<Appointment> filterBy(
            Long doctorId,
            Long patientId,
            AppointmentStatus status,
            LocalDate date) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (doctorId != null) {
                predicates.add(cb.equal(root.get("doctor").get("id"), doctorId));
            }
            if (patientId != null) {
                predicates.add(cb.equal(root.get("patient").get("id"), patientId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (date != null) {
                predicates.add(cb.equal(root.get("appointmentDate"), date));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
