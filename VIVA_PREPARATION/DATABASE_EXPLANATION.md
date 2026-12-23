# Database Explanation

The application uses H2, a relational database. In normal runs it writes to a local H2 file. Hibernate uses the entity classes to create/update the schema.

## Tables

### `app_users`

Stores every account: generated `id`, `name`, unique `email`, BCrypt-hashed `password`, and `role`. The role is stored as text (`TUTOR` or `LEARNER`) so the database does not depend on enum ordering.

### `tutor_profiles`

Stores the tutor's `bio` and comma-separated `subjects`. `user_id` is a unique foreign key to `app_users.id`. A tutor can have one profile; a learner does not need a tutor profile.

### `time_slots`

Stores the owning tutor's ID, `start_time`, `end_time` and `available` flag. `tutor_id` refers to `app_users.id`. A pending request is treated as temporarily unavailable by the API even though the database flag changes to false only after confirmation. When a future confirmed booking is cancelled, it becomes true.

### `session_requests`

Stores one tutoring request: `learner_id`, `tutor_id`, `time_slot_id`, `topic`, `status` and `created_at`. The three ID columns are foreign keys. Status is stored as text and initially is `PENDING`.

### `notifications`

Stores the recipient's `user_id`, message, creation time and `is_read` flag. The user ID is a foreign key to `app_users.id`. A notification is only returned to its recipient.

## Primary keys and foreign keys

A primary key uniquely identifies a row. Each table uses a generated numeric `id`. A foreign key stores another row's primary key and keeps relationships connected. For example, `session_requests.time_slot_id` points to the exact time slot requested.

## Relationships

- One `AppUser` tutor has zero or one `TutorProfile`; each profile belongs to one user (one-to-one).
- One tutor can publish many `TimeSlot` rows; each slot has one tutor (one-to-many / many-to-one).
- One learner can create many `SessionRequest` rows; each request has one learner.
- One tutor can receive many session requests; each request identifies one tutor.
- One time slot can be referenced by booking requests over time; an active request is exclusive while pending or confirmed.
- One user can receive many `Notification` rows; each notification belongs to one user.

## How a booking is stored

1. A learner selects a time slot and submits a topic.
2. The API creates a `session_requests` row with the learner ID, tutor ID, selected slot ID and `PENDING`.
3. On acceptance, the same row changes to `CONFIRMED`, the slot's `available` field becomes false, and a notification is inserted for the learner.
4. On decline, the request becomes `DECLINED` and a notification is inserted.
5. On cancellation of a future confirmed request, its status becomes `CANCELLED` and the slot becomes available again.

Status changes are updates to the existing request, so history remains instead of erasing the booking record.

## H2 setup

No separate database server is needed. The default JDBC URL is `jdbc:h2:file:./peer-tutoring-db`; the user is `sa` with a blank local-demo password. The H2 web console is available at `/h2-console` while the application is running. The tests use `jdbc:h2:mem:peer-tutoring-test`, an isolated in-memory database.
