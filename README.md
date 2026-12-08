# MedCore Health — Clinical Scheduling & Appointment REST API

An enterprise-grade, full-stack healthcare scheduling platform built with **Java 21**, **Spring Boot 3**, **Spring Security 6 (JWT)**, **Hibernate/JPA**, **MySQL 8**, and **Docker**. Designed to eliminate double-booking race conditions, decouple asynchronous notifications, and provide a responsive Practo/Apollo-inspired clinical portal.

---

## Core Architectural Highlights

* **Concurrency & Double-Booking Prevention:** Uses JPA Optimistic Concurrency Control (`@Version`) on `AppointmentSlot` entities so simultaneous booking requests for the same slot resolve cleanly with `409 Conflict`, verified via multi-threaded `ExecutorService` + `CountDownLatch` integration tests.
* **Stateless JWT Security & RBAC:** Secures endpoints via Spring Security 6 (`OncePerRequestFilter`), BCrypt password hashing, and Role-Based Access Control (`ROLE_PATIENT`, `ROLE_DOCTOR`, `ROLE_ADMIN`), deriving user identity directly from `SecurityContextHolder`.
* **Event-Driven Asynchronous Notifications:** Decouples transactional SMTP email confirmations and 6-digit password reset OTPs from database commit latency using `ApplicationEventPublisher`, `@TransactionalEventListener(phase = AFTER_COMMIT)`, and a custom `@Async` thread pool.
* **Database Optimization & HIPAA-Aligned Auditing:** Eliminates $N+1$ query bottlenecks via JPQL `JOIN FETCH` projections, accelerates range lookups with composite B-Tree indexes, supports Spring Data `Pageable` pagination, and tracks record mutations automatically via `SpringSecurityAuditorAware` (`@CreatedBy`, `@LastModifiedBy`).
* **Embedded Full-Stack Clinical Portal:** Ships with a self-contained web UI (`src/main/resources/static/index.html`) supporting specialist discovery, live slot reservations, patient appointment history/cancellation, OTP password recovery, and an Admin operations console.
* **Production Containerization & Observability:** Includes a multi-stage Eclipse Temurin Java 21 Alpine `Dockerfile` (non-root user), `docker-compose.yml` orchestrating MySQL 8 and the API, Spring Boot Actuator health checks, and interactive OpenAPI/Swagger documentation.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 3, Spring Web, Spring Data JPA, Hibernate |
| **Security** | Spring Security 6, JJWT (JSON Web Tokens), BCrypt |
| **Database** | MySQL 8.0, Composite Indexing, Optimistic Locking (`@Version`) |
| **Async & Mail** | Spring Events, `@TransactionalEventListener`, `@Async`, JavaMailSender |
| **Frontend Portal** | Embedded HTML5, CSS3, Vanilla JavaScript (`fetch` API) |
| **DevOps & Docs** | Docker, Docker Compose, Spring Boot Actuator, OpenAPI 3 / Swagger UI |

---

## Quickstart (Docker Compose — Recommended)

Ensure **Docker Desktop** is running, then launch both MySQL 8 and the application with one command:

```bash
docker compose up --build -d
docker compose downDB_USERNAME=root


DB_USERNAME=root
DB_PASSWORD=your_mysql_password
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_16_char_app_password

./mvnw spring-boot:run

Save `README.md` (`Ctrl + S`), then run your final push in the terminal:

```powershell
git add .
git commit -m "feat(phase-5): complete Dockerization, Actuator health checks, clinical portal UI, OTP password recovery, and README"
git push origin main
