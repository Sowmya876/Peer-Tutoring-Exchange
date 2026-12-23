# Project Explanation

## What is Peer Tutoring Exchange?

PeerLink is a web application that connects students who want help with students willing to teach. A user registers as either a **TUTOR** or a **LEARNER**. Tutors publish subjects, a short biography and future time slots. Learners browse tutors and ask for one of the open times.

## Problem it solves

Students often need help in a subject but may not know which classmate can teach it or when that person is free. PeerLink puts profiles and available times in one place and records requests so both students can see the agreed status.

## How the application works

1. The browser loads the static HTML, CSS and JavaScript from Spring Boot.
2. A new student registers with a name, email, password and role.
3. Spring Security checks login credentials and keeps the signed-in identity in a server-side HTTP session.
4. The browser calls REST endpoints. It never uses an ID from the page as proof of identity.
5. Controllers pass requests to services. Services apply rules and use repositories to read or save entities.
6. Spring Data JPA and Hibernate store entity data in the H2 database.
7. When a tutor accepts or declines a learner's request, a notification is saved for that learner.

## Major features

### Accounts and security

The registration endpoint validates required fields and stores a BCrypt password hash rather than plain text. Tutor and learner screens call APIs protected by Spring Security. Session cookies identify the account. Browser write requests also send a CSRF token.

### Tutor profiles

Tutors can create or edit their biography and comma-separated subjects. Learners can browse profiles or search the subjects field. Public tutor responses do not include email addresses.

### Time slots

Tutors can publish future start and end times. The application rejects invalid times and overlapping slots belonging to the same tutor. A database lock serializes slot creation for the same tutor, so two simultaneous requests cannot both pass the overlap check.

### Booking requests

Learners request an available future slot and enter a topic. The new status is `PENDING`; while that request is active, the slot is hidden from other learners. The owning tutor can accept it (`CONFIRMED`) or decline it (`DECLINED`). Accepting makes the slot unavailable in the database. A lock on the slot and the status checks prevent a second learner from getting a confirmed booking for the same slot.

### Cancellation and completion

A learner may cancel a pending request. Either participant may cancel a confirmed session before its start time. Cancellation makes the slot available again. A tutor can mark a confirmed session `COMPLETED` after its end time. Completed sessions cannot be cancelled.

### Notifications and history

The application saves a notification for the learner when a tutor accepts or declines. It also notifies the other participant about cancellation and informs the learner when a session is completed. Each user's booking and notification lists are filtered using the signed-in account.

## Main source files

- `PeerTutoringExchangeApplication.java` starts Spring Boot.
- `model/` contains the database entities and enums.
- `repository/` contains Spring Data database operations.
- `service/` contains the business rules.
- `api/ApiController.java` defines the HTTP endpoints.
- `config/SecurityConfig.java` configures account lookup, password hashing, CSRF and route access.
- `config/DemoData.java` creates the demo tutor and learner on the first empty database start.
- `src/main/resources/static/` contains the browser interface.

## Authentication choice and limits

The application uses Spring Security's regular form login with a server-side session. It does **not** use JWT: JWT is not required by the project brief, and a session is simpler to understand and revoke. The browser sends the session cookie automatically. The server derives the current user from the authenticated principal for personal data and ownership checks. A URL booking ID only selects a record; it does not grant access to that record.

The demo is designed for local coursework. Before public deployment, configure HTTPS, replace the demonstration accounts, add an account recovery/email verification policy, and review operational database and security settings.
