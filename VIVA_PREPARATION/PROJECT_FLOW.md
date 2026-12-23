# Project Flow

## Simple diagram

```text
┌──────────────────────┐
│ Browser UI           │
│ HTML + CSS + JS      │
└──────────┬───────────┘
           │ HTTPS-style HTTP + JSON + session cookie + CSRF token
           ▼
┌──────────────────────┐
│ Spring Security      │  Checks login session and write-request token
└──────────┬───────────┘
           ▼
┌──────────────────────┐
│ REST Controller      │  Validates/receives the HTTP request
└──────────┬───────────┘
           ▼
┌──────────────────────┐
│ Service              │  Applies role, ownership and booking rules
└──────────┬───────────┘
           ▼
┌──────────────────────┐
│ Spring Data JPA      │  Repository query and save operations
└──────────┬───────────┘
           ▼
┌──────────────────────┐
│ Hibernate + H2       │  Relational tables on disk
└──────────────────────┘
```

## Learner requesting a session

1. The learner registers and signs in. Spring Security creates a server-side session and sends a session cookie to the browser.
2. The learner searches `/api/tutors`, optionally with a subject.
3. The browser opens a tutor profile and loads future available slots.
4. The learner selects a slot and adds a topic.
5. The controller validates the booking request and obtains the logged-in user from the security principal.
6. The booking service locks the selected slot, verifies that it is still available and future, and checks for an active request.
7. The service stores a `PENDING` session request.
8. The tutor sees the request in their own booking list.

## Tutor accepting

1. The tutor signs in and loads their bookings.
2. The tutor selects Accept for a pending request.
3. The service verifies the request belongs to that tutor and locks the slot.
4. It checks the request is still pending and the slot has not been taken.
5. It changes the request to `CONFIRMED` and sets the slot unavailable in the same transaction.
6. It creates a notification for the learner.

Declining follows the same ownership/status checks, changes the request to `DECLINED` and notifies the learner without reserving the slot.

## Cancellation and history

1. A participant asks to cancel a booking.
2. The service verifies the signed-in account is the learner or tutor in that booking.
3. For a confirmed session, it also verifies the slot has not started yet.
4. The request becomes `CANCELLED`. A confirmed future slot is made available again, and the other participant receives a notification.
5. The booking remains in the database, so it remains visible in history.

## Where to start reading the code

Start at `PeerTutoringExchangeApplication`, then read `ApiController`, `BookingService`, `SessionRequest`, `SessionRequestRepository`, and `SecurityConfig`. This follows the path of a real request from app startup to the database.
