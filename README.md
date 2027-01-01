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

## Lab 03 profile and tutoring listing API

Lab 03 adds a second, simple REST API package at `edu.sst.peertutoringexchange`. It runs in the same Spring Boot application and uses the same H2 database. The existing Lab 02 app, routes, and services remain in `com.example.peertutoring`.

### Database setup

No new database is needed. The API uses the configured H2 database. Hibernate creates the Lab 03 tables with the existing `spring.jpa.hibernate.ddl-auto=update` setting. A tutoring offer's `ownerId` must be the ID of a profile created with `POST /api/profiles`.

### Request examples

Create a profile:

```json
{
  "name": "Alex Morgan",
  "email": "alex@example.test",
  "bio": "Patient tutor for Java and programming.",
  "tags": ["java", "programming"]
}
```

Create a tutoring offer using the profile ID returned above:

```json
{
  "title": "Java fundamentals",
  "topic": "Variables, methods, and classes",
  "learnerLevel": "Beginner level",
  "tags": ["java", "programming"],
  "ownerId": 1
}
```

Tags can be an empty array when creating or replacing a record. In a PATCH request, send only the fields to change. An empty object is a successful no-op, and `"tags": []` clears tags. Required fields supplied as `null` are rejected.

### Lab 03 endpoints

| Method | Path | Result |
|---|---|---|
| `POST` | `/api/profiles` | Create a profile |
| `GET` | `/api/profiles?page=0&size=10` | List profiles in pages |
| `GET` | `/api/profiles/{id}` | Read one profile |
| `PUT` | `/api/profiles/{id}` | Replace a profile |
| `PATCH` | `/api/profiles/{id}` | Update supplied profile fields |
| `GET` | `/api/profiles/search?tag=java&page=0&size=10` | Search profiles by a tag |
| `POST` | `/api/listings` | Create a tutoring offer |
| `GET` | `/api/listings?page=0&size=10` | List offers in pages |
| `GET` | `/api/listings/{id}` | Read one offer |
| `PUT` | `/api/listings/{id}` | Replace an offer |
| `PATCH` | `/api/listings/{id}` | Update supplied offer fields |
| `GET` | `/api/listings/search?tag=java&page=0&size=10` | Search offers by a tag |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | List offers for a profile |

Collection pages sort by generated ID ascending. Page numbers start at 0. The default page size is 10, and accepted sizes are 1 through 100. A page with no results returns HTTP 200 with an empty `content` list. Page responses contain `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`.

Profile names and offer titles must have 2 to 100 nonblank characters after trimming. Emails must be valid and no longer than 254 characters. Bios, topics, and learner levels must have 5 to 1000 nonblank characters. Each tag must have 1 to 40 nonblank characters, and a record can have at most 10 tags.

Lab 03 endpoints are available without a login so they can be exercised directly in Postman. The existing Lab 02 protected routes keep their original sign-in and CSRF behavior.

### Import and run the Postman collection

1. Start the app with `.\mvnw.cmd spring-boot:run`.
2. In Postman, choose **Import** and select `postman/Lab03-Peer-Tutoring-Exchange.postman_collection.json`.
3. Run **Create profile** first. The collection stores its returned ID in `profileId` and `ownerId`.
4. Run **Create listing** next. The collection stores its returned ID in `offerId`.
5. Run the list, get, search, update, and error examples. Requests named with 400, 404, or 409 are expected to demonstrate those error responses.

Validation and malformed request errors use an `ErrorResponse` with `status`, `message`, `path`, and an `errors` object. Unexpected server errors return a safe 500 message and are logged by the application.

## Tests

```powershell
.\mvnw.cmd test
```

Tests use a separate in-memory H2 database and cover overlap prevention, exclusive booking, slot release on cancellation, notifications, and tutor ownership.

Lab 03 integration tests cover profile and listing writes, validation, PATCH behavior, duplicate email, missing owner/profile, search, paging, sorting, malformed JSON and parameter errors, HTTP 405/415 handling, and the safe 500 response.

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
