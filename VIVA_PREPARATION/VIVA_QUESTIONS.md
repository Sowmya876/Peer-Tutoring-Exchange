# Viva Questions and Simple Answers

## Project and architecture

1. **What is Peer Tutoring Exchange?**  
   It is a web app where learners find peer tutors, request time slots and follow the request status.

2. **What problem does it solve?**  
   It helps students discover classmates who can teach particular subjects and coordinate a tutoring time.

3. **Who are the two user roles?**  
   Tutor and learner. Tutors publish profiles and slots; learners browse and request sessions.

4. **What are the main layers?**  
   The browser, REST controller, service, repository, and database/entity layers.

5. **Why separate controllers and services?**  
   Controllers handle HTTP details. Services hold business rules, which keeps rules organized and reusable.

6. **What happens when the project starts?**  
   Spring Boot configures the app, connects to H2, creates/updates tables and starts the embedded web server.

7. **What is the entry point class?**  
   `PeerTutoringExchangeApplication`; its `main` method calls `SpringApplication.run`.

8. **What technologies did you use?**  
   Java, Spring Boot, Spring Web, Spring Data JPA, Spring Security, H2, Maven, Bootstrap, HTML, CSS, JavaScript and Swagger UI.

## Java concepts

9. **What is a class?**  
   A class is a blueprint for objects. `AppUser` describes the fields an account has.

10. **What is an object?**  
    An object is one instance of a class, such as a tutor account with its own ID and email.

11. **What is encapsulation?**  
    It keeps state private and provides methods to access or change it in a controlled way.

12. **Why use enums?**  
    Enums restrict values to a known set, such as `TUTOR`/`LEARNER` and the booking statuses.

13. **What is an interface?**  
    It defines operations without necessarily implementing them. Spring Data creates repository implementations from interfaces.

14. **What is a Java record?**  
    A concise immutable data carrier. The API uses records for request and response data.

15. **What is `Optional`?**  
    It represents a value that may be missing, such as a user lookup that finds no account.

16. **What is a collection?**  
    It stores a group of objects. The API uses `List` for tutors, bookings, slots and notifications.

17. **What is an exception?**  
    An object that reports an error. The application uses status exceptions for conditions such as a slot conflict.

## Spring Boot and REST

18. **What is Spring Boot?**  
    A framework that simplifies Spring application setup and runs an embedded server with sensible defaults.

19. **What is a REST API?**  
    A set of HTTP endpoints used by clients to work with application resources, often using JSON.

20. **What does GET do?**  
    It reads data, for example `GET /api/tutors`.

21. **What does POST do?**  
    It creates data or triggers an operation, such as requesting a tutoring session.

22. **What does PUT do?**  
    It creates or replaces a resource, such as saving a tutor profile.

23. **What does DELETE do?**  
    It removes a resource, such as an unused time slot.

24. **What is a controller?**  
    A component that maps HTTP paths and methods to Java operations.

25. **What is a service?**  
    A component that performs application work and applies business rules.

26. **What is a repository?**  
    A component that reads and writes data in the database.

27. **What is dependency injection?**  
    Spring creates required objects and supplies them to other objects, usually through constructors.

28. **What is Swagger UI?**  
    A web page generated from OpenAPI metadata that describes and helps try API endpoints.

## Database and JPA

29. **What is JPA?**  
    A Java standard for mapping objects to relational database tables.

30. **What is Hibernate?**  
    The JPA implementation used here to translate entity operations into SQL.

31. **What is an entity?**  
    A Java class that maps to a database table.

32. **What is a primary key?**  
    A value that uniquely identifies a row in its table.

33. **What is a foreign key?**  
    A column that refers to a row in another table, connecting related records.

34. **What is a one-to-one relationship in this project?**  
    A tutor user has at most one tutor profile, and the profile belongs to one user.

35. **How is a session request related to other tables?**  
    It refers to the learner, tutor and selected time slot through foreign keys.

36. **Why use H2?**  
    H2 is lightweight and runs locally, so the project does not require installing a separate database server.

## Booking rules and validation

37. **How do you prevent overlapping slots?**  
    The service compares the proposed interval with the tutor's existing intervals and rejects an overlap.

38. **What does the interval comparison mean?**  
    Two intervals overlap when the new start is before the old end and the new end is after the old start.

39. **How do you prevent duplicate confirmations?**  
    The slot is locked during booking operations, checked for availability and active requests, then reserved in the same transaction as confirmation.

40. **Why use a database lock?**  
    It serializes competing requests so two transactions cannot both treat the same slot as free.

41. **Who can accept or decline a request?**  
    Only the tutor recorded on that request.

42. **How do you stop one learner seeing another learner's bookings?**  
    The backend gets the signed-in user from Spring Security and queries only that user's bookings.

43. **How does a cancelled booking make its slot available again?**  
    The service changes the booking to `CANCELLED` and sets the slot's `available` flag to true if a confirmed future session was cancelled.

44. **Can a completed session be cancelled?**  
    No. The service rejects cancellation for completed sessions.

45. **When can a tutor complete a session?**  
    When the request is confirmed and the slot's end time has passed.

46. **What is validation?**  
    Checking input before processing it. For example, email format, required values, password length and date order are validated.

47. **What does HTTP 409 mean here?**  
    Conflict: the request conflicts with current state, such as trying to book an unavailable slot.

## Authentication and security

48. **How does authentication work?**  
    Spring Security checks the email and password, then stores the authenticated identity in a server-side session.

49. **Why not trust a user ID in the URL?**  
    A URL ID can be changed by a caller. The backend derives the current user from the authenticated session and checks record ownership.

50. **Does this project use JWT?**  
    No. The assignment does not require JWT, so a regular server session was chosen because it is simpler for a beginner and easy to revoke.

51. **Are passwords stored as plain text?**  
    No. BCrypt hashes them before saving.

52. **What is CSRF?**  
    Cross-site request forgery is when a malicious page tries to make a user's browser submit an unwanted request. The app requires a CSRF token for browser write requests.

53. **Why are tutor email addresses not shown in public profiles?**  
    Public profile responses include only the data needed for discovery, reducing unnecessary personal-data exposure.

54. **What security work would be needed before production?**  
    Use HTTPS, replace demo credentials, secure production database secrets, consider account verification/recovery and review deployment settings.
