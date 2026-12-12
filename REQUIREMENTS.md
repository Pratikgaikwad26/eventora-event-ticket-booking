# EVENTORA – Requirements Compliance Tracker

Status values: `Pending`, `In Progress`, `Implemented`, `Tested`, `Verified`

| ID | Category | Requirement | Implementation | Test | Status |
|----|----------|-------------|----------------|------|--------|
| R-01 | Setup | Monolithic Spring Boot 3 + Java 17 backend structure (`config`, `controller`, `service`, `repository`, `entity`, `dto`, `security`, `exception`) | `backend/pom.xml`, `backend/src/main/java/com/eventora/*` | `EventoraBackendApplicationTests` | Verified |
| R-02 | Setup | PostgreSQL Docker Compose setup with environment variables & `.env.example` | `docker-compose.yml`, `.env.example`, `.gitignore` | `docker compose up -d` + `.\mvnw.cmd test` (`PostgreSQL 16.16`) | Verified |
| R-03 | Setup | Fresh Git repository initialized with AI Co-authored-by commits | `.git` | `git log -1` | Verified |
| R-04 | Auth | User entity (`id`, `name`, `email`, `password`, `role`, `createdAt`), unique email, BCrypt password, USER default role | `entity/User.java`, `entity/Role.java`, `repository/UserRepository.java` | `AuthRegistrationTest` | Verified |
| R-05 | Auth | `POST /api/auth/register` & `POST /api/auth/login` with JWT authentication and admin seed initialization | `controller/AuthController.java`, `service/AuthService.java`, `security/JwtService.java`, `config/AdminSeeder.java` | `AuthRegistrationTest`, `AuthLoginAndSecurityTest`, `JwtServiceTest` | Verified |
| R-06 | Security | Spring Security JWT filter, role-based access (`ADMIN` vs `USER`), own-booking isolation | `config/SecurityConfig.java`, `security/JwtAuthenticationFilter.java`, `security/CustomUserDetailsService.java` (Event/Booking role rules pending Phases 3–5) | `AuthLoginAndSecurityTest` | In Progress |
| R-07 | Events | Event entity (`id`, `eventCode`, `name`, `description`, `venue`, `category`, `eventDateTime`, `ticketPrice`, `availableSeats`, `createdAt`) | Pending | Pending | Pending |
| R-08 | Events | `POST /api/events`, `GET /api/events`, `GET /api/events/search`, `PUT /api/events/{id}`, `DELETE /api/events/{id}`, `POST /api/events/{id}/add-seats` | Pending | Pending | Pending |
| R-09 | Booking | Booking entity (`id`, `user`, `event`, `numberOfTickets`, `totalPrice`, `bookingDateTime`, `status`) | Pending | Pending | Pending |
| R-10 | Booking | `POST /api/events/{id}/book`, `GET /api/bookings/me`, transactional pessimistic locking for oversell prevention | Pending | Pending | Pending |
| R-11 | Cancel | `POST /api/bookings/{id}/cancel`, ownership & start-time checks, seat restoration, double-cancel prevention | Pending | Pending | Pending |
| R-12 | Errors | Centralized `@RestControllerAdvice` JSON error handling without stack traces | Pending | Pending | Pending |
| R-13 | Frontend | React + Vite + Tailwind + Axios + React Router SPA (Auth, Events, Search/Filter, Booking Modal, My Bookings, Admin Dashboard) | Pending | Pending | Pending |
| R-14 | Testing | TDD Red-Green-Refactor backend tests (45 scenarios) & frontend Vitest + RTL tests | Pending | Pending | Pending |
| R-15 | Docs | Complete `README.md`, `My AI Usage`, `prompts/` exports, `screenshots/`, final audit | Pending | Pending | Pending |
