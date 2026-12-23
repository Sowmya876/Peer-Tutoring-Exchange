# Java Concepts Used in This Project

## Classes and objects

A class describes a kind of thing; an object is one instance of it. `AppUser` describes account data. A saved tutor account is an `AppUser` object with its own ID, name and role.

```java
AppUser learner = new AppUser("Jamie", "jamie@example.test", hashedPassword, Role.LEARNER);
```

## Fields, constructors and methods

Fields store object state. A constructor supplies the first values. Methods perform actions. The entity constructors initialize account, slot and booking objects, while getters allow other Java classes to read their values.

## Encapsulation

Encapsulation keeps data and the operations on that data together. Entity fields are private; code uses methods instead of directly changing fields. For example, `TimeSlot.setAvailable(false)` changes whether a slot may be requested.

## Enums

An enum is a fixed list of allowed values. `Role` allows `TUTOR` or `LEARNER`; `BookingStatus` allows the known booking states. Enums reduce mistakes such as misspelling a status string.

## Packages and imports

Packages organize source code by purpose: `model`, `repository`, `service`, `api` and `config`. An import lets a Java file use a class from another package without writing its full package name each time.

## Interfaces

An interface describes methods a class or implementation provides. `JpaRepository<AppUser, Long>` is a Spring Data interface; Spring creates its implementation at runtime. The application declares which entity and ID type it works with.

## Collections and streams

`List<T>` represents an ordered group of values. The code uses lists for tutors, slots, bookings and notifications. Streams allow readable transformations such as mapping entities to API response objects:

```java
return results.stream().map(this::toTutorResponse).toList();
```

This means: take each profile, convert it to a tutor response, and collect the results into a list.

## `Optional`

An `Optional<T>` represents a value that may be absent. A repository lookup returns an `Optional<AppUser>` because a matching email may not exist. The service turns a missing record into a clear HTTP error.

## Exceptions

Exceptions communicate a failure. `ResponseStatusException` carries an HTTP status and message, for example `409 Conflict` when a slot is already taken. The API exception handler turns these into JSON error responses.

## Records

Java records are concise immutable data carriers. `RegisterRequest` and `TutorResponse` hold data coming into or going out of the API; they do not represent database tables.

## Annotations

Annotations provide metadata that Spring, Hibernate or validation reads. Examples:

- `@Entity`: map a class to a database table.
- `@Id`: mark the database primary key.
- `@RestController`: expose HTTP endpoints that return data.
- `@Valid`: check request fields before executing the method.
- `@Transactional`: run related database operations as one transaction.

## `LocalDateTime`

`LocalDateTime` represents a local date and clock time, such as a campus tutoring slot. It has no time-zone offset. For a real service spanning multiple time zones, store an agreed time zone or use `Instant`/`OffsetDateTime`.

## Access modifiers

`public` members can be used from other packages; `private` members are limited to their class; `protected` no-argument entity constructors allow JPA to create entity instances while discouraging normal application code from using them.
