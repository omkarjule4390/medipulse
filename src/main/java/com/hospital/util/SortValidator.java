package com.hospital.util;

import com.hospital.exception.BusinessException;
import org.springframework.data.domain.Sort;

import java.util.Set;

public class SortValidator {

    private SortValidator() {
        // Utility class
    }

    public static final Set<String> ALLOWED_PATIENT_SORT_FIELDS = Set.of(
            "id", "name", "email", "phone", "dateOfBirth", "gender", "createdAt"
    );

    public static final Set<String> ALLOWED_DOCTOR_SORT_FIELDS = Set.of(
            "id", "name", "email", "phone", "specialization", "experienceYears", "createdAt"
    );

    public static final Set<String> ALLOWED_APPOINTMENT_SORT_FIELDS = Set.of(
            "id", "appointmentDate", "appointmentTime", "status", "reason", "createdAt"
    );

    public static void validate(Sort sort, Set<String> allowedFields) {
        if (sort == null || sort.isUnsorted()) {
            return;
        }
        for (Sort.Order order : sort) {
            if (!allowedFields.contains(order.getProperty())) {
                throw new BusinessException("Sorting by property '" + order.getProperty() +
                        "' is not allowed. Allowed properties: " + allowedFields);
            }
        }
    }
}
