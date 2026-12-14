# TalentaNusa HRIS API

A clean, modular-monolith **Human Resource Information System (HRIS) & People Operations** backend built with **Java 17**, **Spring Boot 3.4**, **PostgreSQL**, **Flyway**, **Spring Security (JWT + RBAC)**, **Gradle**, and **Docker**.

---

## Architecture Overview

TalentaNusa follows a **Modular Monolith** design (`com.talentanusa.api.modules.*`) backed by schema-isolated PostgreSQL tables:

| Module | PostgreSQL Schema | Responsibilities |
| :--- | :--- | :--- |
| `identity` | `identity` | JWT authentication, refresh-token rotation, role-based access control (`ADMIN`, `HR_MANAGER`, `RECRUITER`, `MANAGER`, `EMPLOYEE`) |
| `organization` | `org` | Company profile, branch offices (with timezone), departments, job positions & grade bands |
| `workforce` | `workforce` | Employee directory, dynamic JPA Specification filtering, onboarding, transfers & promotions (`employee_mutations`) |
| `attendance` | `workforce` | Daily clock-in/clock-out tracking, automatic lateness & early-leave minute calculation, HR daily summary |
| `talent` | `talent` | Job requisitions (`OPEN`/`PAUSED`/`CLOSED`) and applicant hiring pipeline (`APPLIED` -> `SCREENING` -> `ASSESSMENT` -> `INTERVIEW` -> `OFFER` -> `HIRED`) |
| `engagement` | `engagement` | Pinned company announcements, core-value peer recognition points, and recognition leaderboard |
| `dashboard` | *cross-module* | Aggregated HR metrics for executive overview |

---

## Tech Stack

- **Language & Runtime**: Java 17
- **Framework**: Spring Boot 3.4.3 (Web, Data JPA, Security, Validation, Actuator)
- **Database & Migrations**: PostgreSQL 16 + Flyway (`V1__init_schema.sql`, `V2__seed_roles_and_org.sql`)
- **API Documentation**: OpenAPI 3 / Swagger UI (`springdoc-openapi`)
- **Authentication**: Stateless JWT (`jjwt 0.12.6`) + SHA-256 hashed refresh tokens + BCrypt passwords
- **Error Handling**: RFC 7807 `ProblemDetail` via `@RestControllerAdvice`
- **Build & Container**: Gradle 8.12 Wrapper (`gradlew`) + multi-stage `Dockerfile` + `docker-compose.yml`

---

## Quick Start with Docker

1. Copy the sample environment file if needed:
   ```bash
   cp .env.example .env
   ```
2. Start PostgreSQL and the API:
   ```bash
   docker compose up --build
   ```
3. Open Swagger UI at:
   - `http://localhost:8080/swagger-ui.html`
   - Health check: `http://localhost:8080/actuator/health`

---

## Running Locally (Without Docker for App)

1. Start PostgreSQL (e.g., `docker compose up -d postgres`).
2. Run the application using the Gradle Wrapper:
   - Windows: `.\gradlew.bat bootRun`
   - Linux/macOS: `./gradlew bootRun`
3. Run tests (uses in-memory H2 in PostgreSQL mode + Flyway):
   - Windows: `.\gradlew.bat test`
   - Linux/macOS: `./gradlew test`

---

## Demo Accounts (Seeded Automatically on First Run)

| Role | Email | Password |
| :--- | :--- | :--- |
| Admin & HR Manager | `hr.admin@talentanusa.id` | `Password123!` |
| Employee | `budi.santoso@talentanusa.id` | `Password123!` |

---

## Key API Endpoints (`/api/v1`)

- **Auth**: `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout`, `GET /auth/me`
- **Organization**: `GET /org/company`, `GET/POST /org/branches`, `GET/POST /org/departments`, `GET/POST /org/positions`
- **Workforce**: `GET/POST /workforce/employees`, `GET /workforce/employees/{id}`, `GET/POST /workforce/employees/{id}/mutations`
- **Attendance**: `POST /attendance/clock-in`, `POST /attendance/clock-out`, `GET /attendance/my`, `GET /attendance/summary`, `GET /attendance/daily`
- **Talent**: `GET/POST /talent/openings`, `GET /talent/openings/{openingId}/applicants`, `POST /talent/applicants`, `PATCH /talent/applicants/{applicantId}/stage`
- **Engagement**: `GET/POST /engagement/announcements`, `GET/POST /engagement/recognitions`, `GET /engagement/leaderboard`
- **Dashboard**: `GET /dashboard/overview`

