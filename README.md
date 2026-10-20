# Hospital Management System REST API

A complete, production-ready, database-backed **Hospital Management System** built with **Java 17**, **Spring Boot 3.3.x**, **Hibernate / Spring Data JPA**, **PostgreSQL**, and **Flyway**.

The system provides robust RESTful APIs to manage **Patients**, **Doctors**, and **Appointments**, implementing real-world enterprise design patterns, transaction boundaries, dynamic query filtering, custom JPQL queries, and explicit solutions to Hibernate's classic **N+1 query problem**.

---

## Table of Contents
1. [Project Overview](#1-project-overview)
2. [Features](#2-features)
3. [Technology Stack](#3-technology-stack)
4. [Architecture](#4-architecture)
5. [Entity Relationship Diagram](#5-entity-relationship-diagram)
6. [Database Schema](#6-database-schema)
7. [API Endpoints](#7-api-endpoints)
8. [Pagination](#8-pagination)
9. [Sorting](#9-sorting)
10. [Filtering](#10-filtering)
11. [Search](#11-search)
12. [Custom JPQL Queries](#12-custom-jpql-queries)
13. [N+1 Query Problem](#13-n1-query-problem)
14. [Fetch Join Solution](#14-fetch-join-solution)
15. [SQL Logging & Hibernate Statistics](#15-sql-logging--hibernate-statistics)
16. [Transaction Management](#16-transaction-management)
17. [Flyway Database Migrations](#17-flyway-database-migrations)
18. [Environment Variables](#18-environment-variables)
19. [PostgreSQL Setup](#19-postgresql-setup)
20. [Maven Setup](#20-maven-setup)
21. [Maven Wrapper](#21-maven-wrapper)
22. [Docker & Docker Compose Deployment](#22-docker--docker-compose-deployment)
23. [Swagger / OpenAPI Documentation](#23-swagger--openapi-documentation)
24. [Postman Collection](#24-postman-collection)
25. [Testing Strategy](#25-testing-strategy)
26. [Production Deployment](#26-production-deployment)
27. [Troubleshooting Guide](#27-troubleshooting-guide)

---

## 1. Project Overview

The Hospital Management System manages core clinical operations including patient demographics, medical staff credentials, and appointment bookings. It incorporates strict business rules preventing scheduling conflicts, invalid appointment states, and duplicate resource registrations.

Key design principles:
- **Clean Architecture**: Strict separation of concerns (Controller → Service → Repository → Hibernate/JPA → Database).
- **Zero Entity Leaks**: Never expose JPA entities via HTTP endpoints; all requests and responses use strongly validated DTOs.
- **Source of Truth Migrations**: Schema managed exclusively through versioned Flyway migrations (`V1` to `V4`) with `spring.jpa.hibernate.ddl-auto=validate`.
- **Query Optimization**: Highlighting and eliminating N+1 query overhead using JPQL `JOIN FETCH`.

---

## 2. Features

- **Patient Management**: Full CRUD operations, demographic validation, unique email guarantees, and past date-of-birth verification.
- **Doctor Directory**: Specialized medical staff tracking, years of experience validation, and search by clinical specialty.
- **Appointment Scheduling Engine**:
  - Overlap detection for doctors and patients.
  - Future date/time validation for bookings.
  - Enforced status lifecycle transitions: `SCHEDULED` → `COMPLETED` | `CANCELLED` | `NO_SHOW`.
  - Disallow direct transitions from `CANCELLED` to `COMPLETED`.
  - Protect `COMPLETED` appointments from rescheduling or reverting to `SCHEDULED`.
- **Pagination & Sorting**: Universal pagination on all collections with whitelist sort protection preventing property path errors.
- **Dynamic Multi-Parameter Filtering**: Spring Data JPA Specifications enabling flexible query combinations (`doctorId`, `patientId`, `status`, `date`).
- **N+1 Demonstration Endpoints**: Dedicated endpoints comparing naive lazy proxy iteration vs optimized `JOIN FETCH` queries with live Hibernate SQL statistics.
- **Containerized Architecture**: Production-grade multi-stage `Dockerfile` and `docker-compose.yml` with PostgreSQL health checks.

---

## 3. Technology Stack

| Layer / Concern | Technology |
|---|---|
| **Language** | Java 17 (LTS) |
| **Framework** | Spring Boot 3.3.4 |
| **Web Layer** | Spring Web MVC |
| **Persistence** | Spring Data JPA / Hibernate ORM 6.x |
| **Database** | PostgreSQL 16 (H2 in test scope) |
| **Database Migrations**| Flyway Database Migrations |
| **Validation** | Jakarta Bean Validation 3.0 (`jakarta.validation`) |
| **Boilerplate Reduction**| Lombok |
| **API Documentation** | Springdoc OpenAPI / Swagger UI 2.6.0 |
| **Logging** | SLF4J + Logback |
| **Testing** | JUnit 5, Mockito, AssertJ, Spring MockMvc |
| **Build & Tooling** | Apache Maven 3.9.x, Maven Wrapper (`mvnw`, `mvnw.cmd`) |
| **Containers** | Docker, Docker Compose |

---

## 4. Architecture

The system strictly enforces layered responsibility:

```
    HTTP Request (JSON)
           ↓
    +-------------------------+
    |       Controller        |  <-- Handles HTTP routing, DTO validation, status codes
    +-------------------------+
           ↓ (DTO)
    +-------------------------+
    |     Service Layer       |  <-- Executes business logic, conflict checks, @Transactional
    +-------------------------+
           ↓ (Entity / Spec)
    +-------------------------+
    |    Repository Layer     |  <-- Spring Data JPA, JPQL, JOIN FETCH, Specifications
    +-------------------------+
           ↓
    +-------------------------+
    |    Hibernate ORM / JPA  |  <-- Session management, 1st-level cache, SQL generation
    +-------------------------+
           ↓
    +-------------------------+
    |   PostgreSQL Database   |  <-- Flyway-managed schema, primary/foreign keys, indexes
    +-------------------------+
```

---

## 5. Entity Relationship Diagram

```mermaid
erDiagram
    PATIENTS ||--o{ APPOINTMENTS : "schedules (1:N)"
    DOCTORS ||--o{ APPOINTMENTS : "attends (1:N)"

    PATIENTS {
        bigint id PK
        varchar name
        varchar email UK
        varchar phone
        date date_of_birth
        varchar gender
        varchar address
        timestamp created_at
        timestamp updated_at
    }

    DOCTORS {
        bigint id PK
        varchar name
        varchar email UK
        varchar phone
        varchar specialization
        int experience_years
        timestamp created_at
        timestamp updated_at
    }

    APPOINTMENTS {
        bigint id PK
        bigint doctor_id FK
        bigint patient_id FK
        date appointment_date
        time appointment_time
        varchar reason
        varchar status
        text notes
        timestamp created_at
        timestamp updated_at
    }
```

---

## 6. Database Schema

The database schema is defined in 4 Flyway migration scripts under `src/main/resources/db/migration/`:

1. **`V1__create_patients.sql`**:
   - `id`: `BIGSERIAL PRIMARY KEY`
   - `name`: `VARCHAR(100) NOT NULL`
   - `email`: `VARCHAR(150) NOT NULL UNIQUE`
   - `phone`: `VARCHAR(25) NOT NULL`
   - `date_of_birth`: `DATE NOT NULL`
   - `gender`: `VARCHAR(20) NOT NULL`
   - `address`: `VARCHAR(255)`
   - `created_at`, `updated_at`: `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

2. **`V2__create_doctors.sql`**:
   - `id`: `BIGSERIAL PRIMARY KEY`
   - `name`: `VARCHAR(100) NOT NULL`
   - `email`: `VARCHAR(150) NOT NULL UNIQUE`
   - `phone`: `VARCHAR(25) NOT NULL`
   - `specialization`: `VARCHAR(100) NOT NULL`
   - `experience_years`: `INT NOT NULL CHECK (experience_years >= 0)`
   - `created_at`, `updated_at`: `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

3. **`V3__create_appointments.sql`**:
   - `id`: `BIGSERIAL PRIMARY KEY`
   - `doctor_id`: `BIGINT NOT NULL REFERENCES doctors(id) ON DELETE RESTRICT`
   - `patient_id`: `BIGINT NOT NULL REFERENCES patients(id) ON DELETE RESTRICT`
   - `appointment_date`: `DATE NOT NULL`
   - `appointment_time`: `TIME NOT NULL`
   - `reason`: `VARCHAR(255) NOT NULL`
   - `status`: `VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'))`
   - `notes`: `TEXT`
   - `created_at`, `updated_at`: `TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`

4. **`V4__add_indexes_and_constraints.sql`**:
   - Indexes on:
     - `idx_patients_email`
     - `idx_doctors_email`
     - `idx_doctors_specialization`
     - `idx_appointments_date`
     - `idx_appointments_status`
     - `idx_appointments_doctor_id`
     - `idx_appointments_patient_id`
     - `idx_appointments_doctor_schedule` on `(doctor_id, appointment_date, appointment_time)`
     - `idx_appointments_patient_schedule` on `(patient_id, appointment_date, appointment_time)`

---

## 7. API Endpoints

### Health Check
| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `GET` | `/api/health` | Service health status check | `200 OK` |

### Patient APIs
| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `POST` | `/api/patients` | Register new patient | `201 CREATED` |
| `GET` | `/api/patients` | List patients (paginated, sorted) | `200 OK` |
| `GET` | `/api/patients/{id}` | Retrieve patient by ID | `200 OK` |
| `PUT` | `/api/patients/{id}` | Update patient record | `200 OK` |
| `DELETE` | `/api/patients/{id}` | Delete patient by ID | `204 NO CONTENT` |
| `GET` | `/api/patients/search?name=...` | Search patients by name | `200 OK` |
| `GET` | `/api/patients/search?email=...` | Search patients by email | `200 OK` |
| `GET` | `/api/patients/upcoming` | Patients with upcoming appointments | `200 OK` |

### Doctor APIs
| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `POST` | `/api/doctors` | Register new doctor | `201 CREATED` |
| `GET` | `/api/doctors` | List doctors (paginated, sorted) | `200 OK` |
| `GET` | `/api/doctors/{id}` | Retrieve doctor by ID | `200 OK` |
| `PUT` | `/api/doctors/{id}` | Update doctor profile | `200 OK` |
| `DELETE` | `/api/doctors/{id}` | Delete doctor by ID | `204 NO CONTENT` |
| `GET` | `/api/doctors/search?name=...` | Search doctors by name | `200 OK` |
| `GET` | `/api/doctors/search?specialization=...` | Search doctors by specialization | `200 OK` |
| `GET` | `/api/doctors/specialization/{specialization}` | Find doctors by exact specialization | `200 OK` |

### Appointment APIs
| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `POST` | `/api/appointments` | Schedule an appointment | `201 CREATED` |
| `GET` | `/api/appointments` | List appointments (paginated, sorted) | `200 OK` |
| `GET` | `/api/appointments/{id}` | Retrieve appointment by ID | `200 OK` |
| `PUT` | `/api/appointments/{id}` | Update appointment or status | `200 OK` |
| `DELETE` | `/api/appointments/{id}` | Delete appointment by ID | `204 NO CONTENT` |
| `GET` | `/api/appointments/search?status=...` | Search appointments by status | `200 OK` |
| `GET` | `/api/appointments/filter?...` | Dynamic filter (doctor, patient, status, date) | `200 OK` |
| `GET` | `/api/appointments/doctor/{doctorId}` | Get appointments for a doctor | `200 OK` |
| `GET` | `/api/appointments/patient/{patientId}` | Get appointments for a patient | `200 OK` |
| `GET` | `/api/appointments/doctor/{doctorId}/upcoming`| Upcoming appointments for a doctor | `200 OK` |

### N+1 Demonstration APIs
| Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `GET` | `/api/demo/appointments/n-plus-one` | Executes naive query generating N+1 SQL queries | `200 OK` |
| `GET` | `/api/demo/appointments/optimized` | Executes single optimized query with `JOIN FETCH` | `200 OK` |

---

## 8. Pagination

All collection endpoints support pagination via standard query parameters:
- `page`: 0-indexed page number (default: `0`, validated `min = 0`)
- `size`: number of records per page (default: `10`, validated `min = 1, max = 100`)

### Example Request
```http
GET /api/patients?page=0&size=5
```

### Standard Paginated Response Structure
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "John Doe",
        "email": "john.doe@example.com",
        "phone": "+1-555-123-4567",
        "dateOfBirth": "1990-05-15",
        "gender": "MALE",
        "address": "123 Main St, New York, NY",
        "createdAt": "2026-09-20T10:00:00",
        "updatedAt": "2026-09-20T10:00:00"
      }
    ],
    "page": 0,
    "size": 5,
    "totalElements": 25,
    "totalPages": 5,
    "first": true,
    "last": false
  }
}
```

---

## 9. Sorting

Sorting is supported across all listing endpoints using property and direction syntax:
- Format: `sort=<property>,<direction>` (e.g. `sort=name,asc` or `sort=createdAt,desc`)

### Whitelist Sort Validation
To protect against invalid property paths and unexpected errors, every entity controller validates requested sort fields against an allowed whitelist:

- **Patients**: `id`, `name`, `email`, `phone`, `dateOfBirth`, `gender`, `createdAt`
- **Doctors**: `id`, `name`, `email`, `phone`, `specialization`, `experienceYears`, `createdAt`
- **Appointments**: `id`, `appointmentDate`, `appointmentTime`, `status`, `reason`, `createdAt`

If an unapproved property is requested, the API returns a structured `400 Bad Request`:
```json
{
  "timestamp": "2026-09-23T20:30:00",
  "status": 400,
  "error": "BUSINESS_RULE_VIOLATION",
  "message": "Sorting by property 'secretField' is not allowed. Allowed properties: [dateOfBirth, name, createdAt, id, phone, gender, email]",
  "path": "/api/patients"
}
```

---

## 10. Filtering

Appointment filtering uses **Spring Data JPA Specifications** to dynamically generate predicates on the database side without retrieving and filtering in-memory:

Supported filter parameters:
- `doctorId` (`Long`)
- `patientId` (`Long`)
- `status` (`SCHEDULED`, `COMPLETED`, `CANCELLED`, `NO_SHOW`)
- `date` (`YYYY-MM-DD`)

### Example Combined Filter Query
```http
GET /api/appointments/filter?doctorId=1&status=SCHEDULED&date=2026-10-15&page=0&size=10
```

---

## 11. Search

Case-insensitive search is supported across entities:
- **Patients**:
  - `GET /api/patients/search?name=John`
  - `GET /api/patients/search?email=john.doe@example.com`
- **Doctors**:
  - `GET /api/doctors/search?name=Sarah`
  - `GET /api/doctors/search?specialization=Cardiology`
- **Appointments**:
  - `GET /api/appointments/search?status=SCHEDULED`

---

## 12. Custom JPQL Queries

The application defines custom JPQL queries in repositories:

### 1. Patients with upcoming scheduled appointments
```java
@Query("""
    SELECT DISTINCT p
    FROM Patient p
    JOIN p.appointments a
    WHERE a.appointmentDate >= :fromDate
    AND a.status = com.hospital.entity.enums.AppointmentStatus.SCHEDULED
    ORDER BY p.name ASC
""")
List<Patient> findPatientsWithUpcomingAppointments(@Param("fromDate") LocalDate fromDate);
```

### 2. Search doctors by specialization (case-insensitive)
```java
@Query("""
    SELECT d
    FROM Doctor d
    WHERE LOWER(d.specialization) = LOWER(:specialization)
    ORDER BY d.name ASC
""")
List<Doctor> findBySpecialization(@Param("specialization") String specialization);
```

### 3. Check for doctor scheduling conflicts (excluding cancelled)
```java
@Query("""
    SELECT COUNT(a) > 0
    FROM Appointment a
    WHERE a.doctor.id = :doctorId
    AND a.appointmentDate = :appointmentDate
    AND a.appointmentTime = :appointmentTime
    AND a.status <> com.hospital.entity.enums.AppointmentStatus.CANCELLED
    AND (:excludeAppointmentId IS NULL OR a.id <> :excludeAppointmentId)
""")
boolean existsDoctorConflict(
    @Param("doctorId") Long doctorId,
    @Param("appointmentDate") LocalDate appointmentDate,
    @Param("appointmentTime") LocalTime appointmentTime,
    @Param("excludeAppointmentId") Long excludeAppointmentId);
```

---

## 13. N+1 Query Problem

### The Problem Explained
In JPA/Hibernate, when an entity (`Appointment`) has `@ManyToOne(fetch = FetchType.LAZY)` relationships to other entities (`Doctor`, `Patient`), retrieving a list of appointments executes:
1. **1 initial SQL query** to fetch $N$ appointments.
2. When iterating over each appointment and accessing `appointment.getDoctor().getName()` and `appointment.getPatient().getName()`, Hibernate encounters uninitialized proxies and fires **individual SQL queries** for each association.
3. This produces **$1 + 2N$ SQL queries** instead of a single query. With 100 appointments, this results in **201 queries** against the database.

### Evidence from Hibernate SQL Logs
When accessing `/api/demo/appointments/n-plus-one`:
```sql
-- Query 1 (Initial appointments list)
select a1_0.id, a1_0.appointment_date, a1_0.appointment_time, a1_0.doctor_id, a1_0.patient_id, a1_0.reason, a1_0.status from appointments a1_0;

-- Query 2 (Lazy fetch Doctor for appointment 1)
select d1_0.id, d1_0.name, d1_0.email, d1_0.specialization from doctors d1_0 where d1_0.id = ?;

-- Query 3 (Lazy fetch Patient for appointment 1)
select p1_0.id, p1_0.name, p1_0.email, p1_0.phone from patients p1_0 where p1_0.id = ?;

-- Query 4 (Lazy fetch Doctor for appointment 2)
select d1_0.id, d1_0.name, d1_0.email, d1_0.specialization from doctors d1_0 where d1_0.id = ?;
... (repeats for each appointment proxy)
```

---

## 14. Fetch Join Solution

### The Solution Explained
Rather than marking associations as `FetchType.EAGER` (which would cause eager loading globally even when not needed), we use JPQL `JOIN FETCH` for the specific query where associations are needed.

```java
@Query("""
    SELECT DISTINCT a
    FROM Appointment a
    JOIN FETCH a.doctor
    JOIN FETCH a.patient
    ORDER BY a.appointmentDate ASC, a.appointmentTime ASC
""")
List<Appointment> findAllWithDoctorAndPatient();
```

### Resulting SQL Execution
When accessing `/api/demo/appointments/optimized`:
```sql
-- Single optimized SQL query retrieving appointment, doctor, and patient together
select distinct a1_0.id, a1_0.appointment_date, a1_0.appointment_time, a1_0.reason, a1_0.status,
       d1_0.id, d1_0.name, d1_0.email, d1_0.specialization,
       p1_0.id, p1_0.name, p1_0.email, p1_0.phone
from appointments a1_0
join doctors d1_0 on d1_0.id = a1_0.doctor_id
join patients p1_0 on p1_0.id = a1_0.patient_id
order by a1_0.appointment_date, a1_0.appointment_time;
```
**Total SQL queries: 1** (regardless of whether there are 10 or 10,000 appointments).

---

## 15. SQL Logging & Hibernate Statistics

In `src/main/resources/application.properties`, SQL queries and binding parameters are enabled for development and demonstration:

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.generate_statistics=true
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.orm.jdbc.bind=TRACE
logging.level.org.hibernate.stat=INFO
```

---

## 16. Transaction Management

Transaction boundaries are managed with Spring's `@Transactional`:
- `@Transactional(readOnly = true)`: Applied to queries, reads, and searches to optimize Hibernate session flush modes and connection handling.
- `@Transactional`: Applied to mutations (`create`, `update`, `delete`):
  - Example in `createAppointment`:
    1. Read and validate doctor existence.
    2. Read and validate patient existence.
    3. Validate conflict criteria.
    4. Persist entity.
  - If any check fails, the transaction is cleanly rolled back and no partial database writes occur.

---

## 17. Flyway Database Migrations

Database schema is strictly versioned with Flyway:
- `spring.jpa.hibernate.ddl-auto=validate`
- **Never use `create` or `update` in production environments.**

Migration directory: `src/main/resources/db/migration/`
- `V1__create_patients.sql`
- `V2__create_doctors.sql`
- `V3__create_appointments.sql`
- `V4__add_indexes_and_constraints.sql`

Flyway automatically validates existing checksums on application startup and executes new migrations incrementally.

---

## 18. Environment Variables

The application is configured using environment variables with sensible local defaults:

| Variable | Default Value | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/hospital_management` | JDBC connection URL |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |
| `SERVER_PORT` | `8080` | Application HTTP port |
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring profile (`dev`, `prod`, `test`) |

See `.env.example` for reference.

---

## 19. PostgreSQL Setup

1. Install and start PostgreSQL 16.
2. Create the target database:
```sql
CREATE DATABASE hospital_management;
```
3. Grant permissions to the user:
```sql
GRANT ALL PRIVILEGES ON DATABASE hospital_management TO postgres;
```
4. Configure connection parameters in `.env` or set environment variables.

---

## 20. Maven Setup

Requirements:
- JDK 17+ installed and `JAVA_HOME` configured.
- Maven 3.8+ (optional if using Maven Wrapper).

Build the project:
```bash
mvn clean install
```

Run the application:
```bash
mvn spring-boot:run
```

---

## 21. Maven Wrapper

The repository includes Maven Wrapper scripts so the project builds reliably even without global Maven installed:

### Windows (PowerShell / Command Prompt)
```cmd
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

### Linux / macOS
```bash
chmod +x ./mvnw
./mvnw clean install
./mvnw spring-boot:run
```

---

## 22. Docker & Docker Compose Deployment

The project contains a production-grade multi-stage `Dockerfile` and `docker-compose.yml` orchestrating PostgreSQL and the backend service.

### Quick Start with Docker Compose
```bash
docker compose up --build -d
```

### Check Running Containers
```bash
docker compose ps
```

### View Application Logs
```bash
docker compose logs -f backend
```

### Stop Services and Clean Up
```bash
docker compose down -v
```

---

## 23. Swagger / OpenAPI Documentation

Interactive Swagger documentation is available once the application starts:

- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 24. Postman Collection

The repository includes an importable Postman collection:
- File path: `postman/Hospital-Management-System.postman_collection.json`
- Preconfigured collection variable: `baseUrl = http://localhost:8080`
- Includes requests covering:
  - Health check
  - Patient CRUD, pagination, sorting, search, upcoming appointments
  - Doctor CRUD, pagination, search, specialization lookups
  - Appointment scheduling, updating, deleting, multi-parameter filtering
  - N+1 demonstration and Fetch Join comparison

---

## 25. Testing Strategy

The test suite covers:
- **Unit Tests**: Service-layer business logic using JUnit 5, Mockito, and AssertJ (`PatientServiceTest`, `DoctorServiceTest`, `AppointmentServiceTest`).
- **Web MVC Tests**: Controller routing, JSON serialization, validation errors, HTTP status codes, and exception handling using `@WebMvcTest` and `MockMvc`.
- **JPA Integration Tests**: Repository custom JPQL, `JOIN FETCH`, conflict queries, and Flyway migration schema validation using `@DataJpaTest` with H2 in PostgreSQL compatibility mode.

Run all tests:
```bash
.\mvnw.cmd clean test
```

---

## 26. Production Deployment

Key production considerations:
1. Set `SPRING_PROFILES_ACTIVE=prod`.
2. Restrict database credentials via cloud secret managers (e.g. AWS Secrets Manager, HashiCorp Vault, Kubernetes Secrets).
3. Tune Hibernate connection pooling (HikariCP) in `application.properties`:
   ```properties
   spring.datasource.hikari.maximum-pool-size=20
   spring.datasource.hikari.minimum-idle=5
   ```
4. Reduce SQL logging verbosity in production:
   ```properties
   spring.jpa.show-sql=false
   logging.level.org.hibernate.SQL=WARN
   ```

---

## 27. Troubleshooting Guide

### 1. Database Connection Refused
- **Error**: `Connection to localhost:5432 refused`
- **Solution**: Ensure PostgreSQL service is running (`systemctl status postgresql` or verify Docker container `docker compose up -d postgres`).

### 2. Flyway Validation Failed
- **Error**: `FlywayException: Validate failed: Migration checksum mismatch`
- **Solution**: Do not modify existing migration scripts that have already run. Create a new incremental migration file (e.g. `V5__...sql`).

### 3. Port Conflict (8080 or 5432)
- **Error**: `Web server failed to start. Port 8080 was already in use.`
- **Solution**: Terminate the existing process using the port, or override the port via `SERVER_PORT=8081 .\mvnw.cmd spring-boot:run`.
