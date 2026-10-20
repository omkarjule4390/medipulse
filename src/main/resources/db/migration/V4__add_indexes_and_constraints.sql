-- Patient indexes
CREATE INDEX idx_patients_email ON patients (email);

-- Doctor indexes
CREATE INDEX idx_doctors_email ON doctors (email);
CREATE INDEX idx_doctors_specialization ON doctors (specialization);

-- Appointment indexes
CREATE INDEX idx_appointments_date ON appointments (appointment_date);
CREATE INDEX idx_appointments_status ON appointments (status);
CREATE INDEX idx_appointments_doctor_id ON appointments (doctor_id);
CREATE INDEX idx_appointments_patient_id ON appointments (patient_id);
CREATE INDEX idx_appointments_doctor_schedule ON appointments (doctor_id, appointment_date, appointment_time);
CREATE INDEX idx_appointments_patient_schedule ON appointments (patient_id, appointment_date, appointment_time);
