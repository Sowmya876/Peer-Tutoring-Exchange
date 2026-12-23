# Peer Tutoring Exchange

PeerLink is a small web application where learners find peer tutors, request available study times, and receive booking updates. Tutors publish a profile and schedule, then accept or decline learner requests.

## Technologies

- Java 25 and Spring Boot 4.0.11
- Spring Web MVC REST API, Spring Data JPA and Spring Security
- H2 file database
- HTML, CSS, Bootstrap 5 and plain JavaScript
- Maven Wrapper
- springdoc-openapi / Swagger UI

## Run locally

1. Install JDK 25.
2. Open a terminal in this project folder.
3. Run:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080).

The Maven Wrapper downloads Maven and project dependencies the first time it runs. The application stores its H2 database in `peer-tutoring-db.mv.db` in the project folder. That file is ignored by Git. To start over, stop the application and remove that specific database file; the demo accounts will be created again on the next start.

## Demo accounts

| Role | Email | Password |
|---|---|---|
| Tutor | `tutor@peerexchange.test` | `tutor123` |
| Learner | `learner@peerexchange.test` | `learner123` |

These are local demonstration credentials, not production credentials. Register a separate account when testing a new workflow. Demo data includes an example tutor profile and two future time slots.

## Database setup

H2 is included, so no separate database installation is needed. The connection is configured in `src/main/resources/application.properties`. Hibernate creates or updates the tables automatically. A slot with a pending or confirmed request is hidden from other learners until it is declined or cancelled. The optional H2 console is at [http://localhost:8080/h2-console](http://localhost:8080/h2-console):

- JDBC URL: `jdbc:h2:file:./peer-tutoring-db`
- User: `sa`
- Password: leave blank

## API and Swagger

Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) for interactive API documentation. The OpenAPI document is at `/v3/api-docs`. Sign in through the web app before trying endpoints that require an authenticated session.

Browser write requests use CSRF protection. For manual API clients, call `GET /api/csrf` first and send its `token` value in the `X-XSRF-TOKEN` header on each `POST`, `PUT`, `PATCH` or `DELETE` request. Keep the same session cookie between these calls.

Main endpoints:

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/csrf` | Obtain the CSRF token used by browser write requests |
| `POST` | `/api/auth/register` | Register a tutor or learner |
| `GET` | `/api/me` | Read the signed-in account |
| `GET` | `/api/tutors?subject=...` | Browse or search tutor profiles |
| `GET` | `/api/tutors/{userId}` | Read a tutor profile |
| `GET` | `/api/tutors/{userId}/slots` | List a tutor's future available slots |
| `GET`, `PUT` | `/api/profile` | Read or save the signed-in tutor's profile |
| `GET`, `POST` | `/api/slots` | List or publish the signed-in tutor's slots |
| `DELETE` | `/api/slots/{slotId}` | Delete an unused slot owned by the tutor |
| `GET`, `POST` | `/api/bookings` | List the signed-in user's bookings or request a session |
| `POST` | `/api/bookings/{id}/accept` | Tutor accepts a pending request |
| `POST` | `/api/bookings/{id}/decline` | Tutor declines a pending request |
| `POST` | `/api/bookings/{id}/cancel` | A participant cancels an eligible booking |
| `POST` | `/api/bookings/{id}/complete` | Owning tutor marks an ended session completed |
| `GET` | `/api/notifications` | List the signed-in user's notifications |
| `PATCH` | `/api/notifications/{id}/read` | Mark the signed-in user's notification read |

## Tests

```powershell
.\mvnw.cmd test
```

Tests use a separate in-memory H2 database and cover overlap prevention, exclusive booking, slot release on cancellation, notifications, and tutor ownership.

## Screenshots

Add your own screenshots here after running the application:

- Home page
- Tutor directory and profile
- Tutor dashboard and available slots
- Learner bookings and notifications

## Project structure

- `src/main/java/.../model` — JPA entities and status enums
- `src/main/java/.../repository` — database queries
- `src/main/java/.../service` — booking and tutor business rules
- `src/main/java/.../api` — REST endpoints, request/response data and error messages
- `src/main/java/.../config` — security and demo data
- `src/main/resources/static` — browser interface
- `src/test/java` — business-rule tests
- `VIVA_PREPARATION` — beginner-oriented project and viva guides

See `VIVA_PREPARATION/PROJECT_EXPLANATION.md` for a guided tour and authentication explanation.
