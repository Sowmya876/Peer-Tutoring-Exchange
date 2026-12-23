# Spring Boot Explanation

## What is Spring Boot?

Spring Boot is a Java framework that makes it easier to create stand-alone applications. It configures common components automatically, starts an embedded web server and lets this project run with the Maven Wrapper.

## What is a REST API?

A REST API exposes application resources through HTTP. This project uses JSON requests and responses. For example, `GET /api/tutors` reads tutor profiles, while `POST /api/bookings` creates a request.

Common HTTP methods used here:

- `GET`: read data.
- `POST`: create a resource or perform a booking action.
- `PUT`: create or replace a tutor profile.
- `PATCH`: update a notification's read state.
- `DELETE`: remove an unused time slot.

## What are controllers?

`ApiController` is the HTTP entry point. Its mapping annotations connect URLs and methods to Java methods. It validates request data and delegates the work to a service. It does not contain the main booking rules.

## What are services?

`TutorService`, `BookingService` and `AccountService` contain application operations and rules. For example, `BookingService.accept` checks the tutor, request status and slot availability before confirming the session.

## What are repositories?

Repositories provide database operations. They extend `JpaRepository`, so basic operations such as `save`, `findById` and `delete` are available without writing SQL. Spring Data also builds queries from method names such as `findByTutorIdOrderByStartTime`.

## What is dependency injection?

Dependency injection means Spring creates objects and supplies the objects they need. For example, Spring supplies `SessionRequestRepository` to `BookingService` through its constructor. This keeps the service from creating its own database connection and makes code easier to test.

## What is JPA?

JPA (Jakarta Persistence API) is a standard for mapping Java objects to relational database rows. Hibernate is the JPA implementation used here. When a service saves an entity, Hibernate generates the SQL needed to write it.

## What is an entity?

An entity is a Java class mapped to a database table. `@Entity` marks it, `@Id` defines its primary key and relationship annotations describe foreign keys. For example, `SessionRequest` refers to its learner, tutor and time slot.

## How does the database connection work?

`application.properties` supplies the H2 JDBC URL and credentials. Spring Boot creates a data source and connection pool. Hibernate reads the entity mappings and updates the database schema. Spring Data repositories use that connection when services save or query entities.

The normal application uses the H2 file `peer-tutoring-db.mv.db`. Tests use the separate `test` profile and an in-memory H2 database, so test data is isolated.

## Request path through the application

```text
Browser → Spring Security → ApiController → Service → Repository
                                              ↓
                                       JPA / Hibernate → H2
```

The response travels back to the browser as JSON. Spring Security checks the session before protected endpoints run. Write requests also require a CSRF token.

If a protected `/api/**` route is called without a valid session, the server returns HTTP `401` JSON rather than redirecting an API client to an HTML login page.

## Validation and error handling

Jakarta Validation annotations such as `@NotBlank`, `@Email` and `@Size` validate request data. `ApiExceptionHandler` formats validation and business-rule failures as JSON. HTTP status codes communicate the result (for example `400`, `403`, `404` and `409`).

## Swagger UI

springdoc reads API mappings and DTOs to generate OpenAPI documentation. Swagger UI provides a browser interface for inspecting and trying endpoints. An endpoint can still require an authenticated session even though it appears in the documentation.
