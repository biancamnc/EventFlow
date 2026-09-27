# EventFlow

Spring Boot event booking platform with concurrency-safe reservations and role-based access. EventFlow lets clients browse category-specific calendars (photographers, DJs, decorators, event venues), check real-time availability, and book services — while providers manage their own schedules and admins approve or reject incoming reservations.

## Features

- **Category-based calendars** — separate browsable calendars for each service category (photographers, DJs, decorations, venues), each showing provider profiles with photos and contact details.
- **Role-based access** — three roles with distinct permissions:
    - **CLIENT** — can create or cancel their own reservations.
    - **PROVIDER** — manages their own availability calendar (marks days as available, booked, or partially available for smaller events).
    - **ADMIN** — approves or rejects pending reservations.
- **Reservation history** — every reservation logs a timestamped trail of actions (created, approved, rejected, cancelled), so both clients and admins can see exactly when each step happened.
- **Instant notifications** — booking a reservation immediately creates an in-app notification with a provisional invoice, without waiting on an email round-trip. A confirmation email is intended to follow once an admin approves the reservation.
- **Concurrency-safe booking** — if two people try to book the same provider for the same date at the same time, only one reservation succeeds; the other receives an immediate, clear conflict response. 
## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Data JPA (Hibernate), Spring Security
- **Database:** PostgreSQL
- **Authentication:** JWT (JJWT library)
- **Build tool:** Maven

## Database Schema

The schema (`src/main/resources/sql/schema.sql`) has 7 tables:

| Table | Purpose |
|---|---|
| `users` | All accounts (clients, providers, admins), with role stored as an enum |
| `categories` | Service categories (Photographer, DJ, Decoration, Venue) |
| `providers` | One-to-one with a user account; linked to a category |
| `availability` | Per-day availability status for each provider |
| `reservations` | Client bookings, with a status lifecycle (PENDING → APPROVED/REJECTED/CANCELLED) |
| `reservation_history` | Timestamped log of every status change on a reservation |
| `notifications` | In-app notifications (invoices, approvals, rejections) |

## Concurrency Handling

This is the core technical challenge the project addresses: **what happens when two clients try to book the same provider for the same date at the same time?**

### The problem with a naive approach

A simple "check availability, then insert" pattern in application code is not safe under concurrency:

```java
if (isAvailable(providerId, date)) {
    saveReservation(...);
}
```

If two requests reach the `isAvailable` check at nearly the same moment, **both** can see the date as free (because neither has committed a reservation yet), and both proceed to insert — resulting in a double booking. This is a classic race condition: the check and the write are not atomic.

### The solution: a database-enforced unique constraint

The `reservations` table has a unique constraint on the combination of provider and date:

```sql
CONSTRAINT uq_reservation_provider_date UNIQUE (provider_id, event_date)
```

(the `availability` table has an equivalent constraint, for the same reason)

Unlike application code, the database **serializes writes** against this constraint: even if two `INSERT` statements arrive at virtually the same instant, PostgreSQL processes them one at a time internally. The first `INSERT` for a given `(provider_id, event_date)` pair succeeds; the second is rejected outright, regardless of how close in time the two requests were. This guarantees correctness independent of application-level timing or thread scheduling.

### How the application surfaces this to the user

In `ReservationService.createReservation()`, the insert is wrapped in a try/catch:

```java
try {
    saved = reservationRepository.save(reservation);
} catch (DataIntegrityViolationException ex) {
    throw new ReservationConflictException(
        "This date has just been booked by someone else. Please choose another date.");
}
```

- The **first** request to reach the database succeeds and returns `200 OK` with the confirmed reservation.
- The **second** (losing) request triggers `DataIntegrityViolationException` from Hibernate, which is translated into a `ReservationConflictException`, caught centrally by `GlobalExceptionHandler`, and returned to the client as `409 Conflict` with a clear message.

This was verified manually by sending two identical booking requests back-to-back for the same provider and date: the first returns `200 OK`, the second returns `409 Conflict`.

## Security & Roles

Authentication uses JWT: on login or registration, the server issues a signed token containing the user's email and role. A custom filter (`JwtAuthFilter`) validates this token on every request and establishes the authenticated user before the request reaches any controller.

Authorization rules:
- `/api/auth/**` — public (registration, login)
- `GET /api/providers/**`, `GET /api/availability/**` — public (anyone can browse calendars)
- All other endpoints require a valid token; role-specific actions (e.g. approving a reservation) are additionally checked against the user's role in the service/controller layer, returning `403 Forbidden` if the role doesn't match.

## Notifications

Reservation events generate in-app notifications immediately, stored in the `notifications` table — no waiting on email delivery:

- **On booking:** a `FICTIVE_INVOICE` notification is created instantly, before any admin action.
- **On approval:** a `RESERVATION_APPROVED` notification is created (a real confirmation email is intended to be sent at this point in a future iteration).
- **On rejection:** a `RESERVATION_REJECTED` notification is created.

## Getting Started

### Prerequisites
- Java 21
- Maven
- PostgreSQL (locally via [Postgres.app](https://postgresapp.com) or any standard installation)

### Setup
1. Create a database named `eventflow`.
2. Run `src/main/resources/sql/schema.sql` against it to create the tables.
3. Configure `src/main/resources/application.properties` with your database credentials and a JWT secret (see `application.properties` for the required keys: `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`, `jwt.secret`).
4. Run the application: `./mvnw spring-boot:run` (or run `EventFlowApplication` directly from your IDE).

The API will be available at `http://localhost:8080`.

## API Overview

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| POST | `/api/providers` | PROVIDER |
| GET | `/api/providers/category/{id}` | Public |
| PUT | `/api/availability` | PROVIDER |
| GET | `/api/availability/provider/{id}` | Public |
| POST | `/api/reservations` | CLIENT |
| DELETE | `/api/reservations/{id}` | CLIENT (own reservations only) |
| PUT | `/api/reservations/{id}/approve` | ADMIN |
| PUT | `/api/reservations/{id}/reject` | ADMIN |
| GET | `/api/reservations/my` | CLIENT |
| GET | `/api/reservations/pending` | ADMIN |
| GET | `/api/reservations/{id}/history` | Authenticated |
| GET | `/api/notifications/my` | Authenticated |
| PUT | `/api/notifications/{id}/read` | Authenticated |

## Future Improvements

- Send a real confirmation email on reservation approval (currently only an in-app notification is created).
- Replace manual role checks in controllers with `@PreAuthorize` annotations for cleaner authorization code.
- Add a frontend for browsing calendars and managing reservations visually.
- Add pagination to list endpoints (providers, reservations, notifications)