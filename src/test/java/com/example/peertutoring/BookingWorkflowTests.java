package com.example.peertutoring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.peertutoring.api.ApiDtos.BookingRequest;
import com.example.peertutoring.api.ApiDtos.ProfileRequest;
import com.example.peertutoring.api.ApiDtos.SlotRequest;
import com.example.peertutoring.model.AppUser;
import com.example.peertutoring.model.BookingStatus;
import com.example.peertutoring.model.Notification;
import com.example.peertutoring.model.Role;
import com.example.peertutoring.model.SessionRequest;
import com.example.peertutoring.model.TimeSlot;
import com.example.peertutoring.model.TutorProfile;
import com.example.peertutoring.repository.NotificationRepository;
import com.example.peertutoring.repository.SessionRequestRepository;
import com.example.peertutoring.repository.TimeSlotRepository;
import com.example.peertutoring.repository.TutorProfileRepository;
import com.example.peertutoring.repository.UserRepository;
import com.example.peertutoring.service.BookingService;
import com.example.peertutoring.service.TutorService;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingWorkflowTests {
    @Autowired private UserRepository users;
    @Autowired private TutorProfileRepository profiles;
    @Autowired private TimeSlotRepository slots;
    @Autowired private NotificationRepository notifications;
    @Autowired private SessionRequestRepository bookings;
    @Autowired private TutorService tutorService;
    @Autowired private BookingService bookingService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
    void preventsOverlappingSlotsForOneTutor() {
        AppUser tutor = createUser(Role.TUTOR);
        profiles.save(new TutorProfile(tutor, "Helpful tutor", "Math"));
        LocalDateTime start = futureStart();
        tutorService.createSlot(tutor, new SlotRequest(start, start.plusHours(1)));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> tutorService.createSlot(
                        tutor, new SlotRequest(start.plusMinutes(30), start.plusHours(2))));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void bookingIsExclusiveCancellationReopensSlotAndAcceptanceNotifiesLearner() {
        AppUser tutor = createUser(Role.TUTOR);
        AppUser learner = createUser(Role.LEARNER);
        AppUser secondLearner = createUser(Role.LEARNER);
        profiles.save(new TutorProfile(tutor, "Helpful tutor", "Math"));
        LocalDateTime start = futureStart();
        TimeSlot slot = slots.save(new TimeSlot(tutor, start, start.plusHours(1)));

        var firstBooking = bookingService.requestSession(learner, new BookingRequest(slot.getId(), "Algebra"));
        assertTrue(tutorService.getAvailableSlots(tutor.getId()).isEmpty());
        ResponseStatusException secondRequest = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.requestSession(
                        secondLearner, new BookingRequest(slot.getId(), "Algebra")));
        assertEquals(HttpStatus.CONFLICT, secondRequest.getStatusCode());

        var confirmed = bookingService.accept(tutor, firstBooking.id());
        assertEquals(BookingStatus.CONFIRMED, confirmed.status());
        assertFalse(slots.findById(slot.getId()).orElseThrow().isAvailable());
        assertTrue(notifications.findByUserIdOrderByCreatedAtDesc(learner.getId()).stream()
                .map(Notification::getMessage)
                .anyMatch(message -> message.contains("accepted")));

        var cancelled = bookingService.cancel(learner, firstBooking.id());
        assertEquals(BookingStatus.CANCELLED, cancelled.status());
        assertTrue(slots.findById(slot.getId()).orElseThrow().isAvailable());
        assertEquals(1, tutorService.getAvailableSlots(tutor.getId()).size());

        var secondBooking = bookingService.requestSession(
                secondLearner, new BookingRequest(slot.getId(), "Algebra"));
        assertEquals(BookingStatus.PENDING, secondBooking.status());
    }

    @Test
    void onlyTheOwningTutorCanAcceptARequest() {
        AppUser tutor = createUser(Role.TUTOR);
        AppUser otherTutor = createUser(Role.TUTOR);
        AppUser learner = createUser(Role.LEARNER);
        profiles.save(new TutorProfile(tutor, "Helpful tutor", "Math"));
        profiles.save(new TutorProfile(otherTutor, "Another tutor", "Science"));
        LocalDateTime start = futureStart();
        TimeSlot slot = slots.save(new TimeSlot(tutor, start, start.plusHours(1)));
        var booking = bookingService.requestSession(learner, new BookingRequest(slot.getId(), "Algebra"));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.accept(otherTutor, booking.id()));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        assertEquals(BookingStatus.PENDING, bookingService.getMyBookings(tutor).getFirst().status());
    }

    @Test
    void onlyAnEndedConfirmedSessionCanBeCompletedAndCompletedSessionsCannotBeCancelled() {
        AppUser tutor = createUser(Role.TUTOR);
        AppUser learner = createUser(Role.LEARNER);
        profiles.save(new TutorProfile(tutor, "Helpful tutor", "Math"));
        TimeSlot pastSlot = slots.save(new TimeSlot(
                tutor, LocalDateTime.now().minusHours(2), LocalDateTime.now().minusHours(1)));
        pastSlot.setAvailable(false);
        SessionRequest booking = new SessionRequest(learner, tutor, pastSlot, "Algebra");
        booking.setStatus(BookingStatus.CONFIRMED);
        SessionRequest savedBooking = bookings.save(booking);

        var completed = bookingService.complete(tutor, savedBooking.getId());

        assertEquals(BookingStatus.COMPLETED, completed.status());
        assertEquals(HttpStatus.CONFLICT, assertThrows(
                ResponseStatusException.class,
                () -> bookingService.cancel(learner, savedBooking.getId())).getStatusCode());
    }

    private AppUser createUser(Role role) {
        String unique = UUID.randomUUID().toString();
        return users.save(new AppUser(
                "Test " + role,
                role.name().toLowerCase() + "-" + unique + "@example.test",
                passwordEncoder.encode("test-password"),
                role));
    }

    private LocalDateTime futureStart() {
        return LocalDateTime.now().plusDays(3).withSecond(0).withNano(0);
    }
}
