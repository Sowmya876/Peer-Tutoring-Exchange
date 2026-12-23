package com.example.peertutoring.service;

import com.example.peertutoring.api.ApiDtos.BookingRequest;
import com.example.peertutoring.api.ApiDtos.BookingResponse;
import com.example.peertutoring.model.AppUser;
import com.example.peertutoring.model.BookingStatus;
import com.example.peertutoring.model.Notification;
import com.example.peertutoring.model.Role;
import com.example.peertutoring.model.SessionRequest;
import com.example.peertutoring.model.TimeSlot;
import com.example.peertutoring.repository.NotificationRepository;
import com.example.peertutoring.repository.SessionRequestRepository;
import com.example.peertutoring.repository.TimeSlotRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final SessionRequestRepository bookings;
    private final TimeSlotRepository slots;
    private final NotificationRepository notifications;

    public BookingService(
            SessionRequestRepository bookings,
            TimeSlotRepository slots,
            NotificationRepository notifications) {
        this.bookings = bookings;
        this.slots = slots;
        this.notifications = notifications;
    }

    @Transactional
    public BookingResponse requestSession(AppUser learner, BookingRequest request) {
        requireRole(learner, Role.LEARNER);
        TimeSlot slot = slots.findByIdForUpdate(request.timeSlotId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Time slot not found."));
        if (!slot.isAvailable() || !slot.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This time slot is no longer available.");
        }
        if (bookings.existsByTimeSlotIdAndStatusIn(slot.getId(), ACTIVE_STATUSES)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A request already exists for this time slot.");
        }
        SessionRequest booking = bookings.save(
                new SessionRequest(learner, slot.getTutor(), slot, request.topic().trim()));
        return toBookingResponse(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(AppUser user) {
        List<SessionRequest> result = user.getRole() == Role.TUTOR
                ? bookings.findByTutorIdOrderByCreatedAtDesc(user.getId())
                : bookings.findByLearnerIdOrderByCreatedAtDesc(user.getId());
        return result.stream().map(this::toBookingResponse).toList();
    }

    @Transactional
    public BookingResponse accept(AppUser tutor, Long bookingId) {
        requireRole(tutor, Role.TUTOR);
        SessionRequest booking = getBooking(bookingId);
        requireBookingTutor(tutor, booking);
        TimeSlot slot = slots.findByIdForUpdate(booking.getTimeSlot().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Time slot not found."));
        requirePending(booking);
        if (!slot.isAvailable() || !slot.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This time slot is no longer available.");
        }
        if (bookings.existsByTimeSlotIdAndStatusIn(slot.getId(), List.of(BookingStatus.CONFIRMED))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another request has already booked this slot.");
        }
        slot.setAvailable(false);
        booking.setStatus(BookingStatus.CONFIRMED);
        notifyUser(booking.getLearner(), "Your tutoring request was accepted by " + tutor.getName() + ".");
        return toBookingResponse(booking);
    }

    @Transactional
    public BookingResponse decline(AppUser tutor, Long bookingId) {
        requireRole(tutor, Role.TUTOR);
        SessionRequest booking = getBooking(bookingId);
        requireBookingTutor(tutor, booking);
        requirePending(booking);
        booking.setStatus(BookingStatus.DECLINED);
        notifyUser(booking.getLearner(), "Your tutoring request was declined by " + tutor.getName() + ".");
        return toBookingResponse(booking);
    }

    @Transactional
    public BookingResponse cancel(AppUser user, Long bookingId) {
        SessionRequest booking = getBooking(bookingId);
        boolean learnerOwns = booking.getLearner().getId().equals(user.getId());
        boolean tutorOwns = booking.getTutor().getId().equals(user.getId());
        if (!learnerOwns && !tutorOwns) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only cancel your own sessions.");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED
                || booking.getStatus() == BookingStatus.DECLINED
                || booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This session cannot be cancelled.");
        }
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            TimeSlot slot = slots.findByIdForUpdate(booking.getTimeSlot().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Time slot not found."));
            if (!slot.getStartTime().isAfter(LocalDateTime.now())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A session cannot be cancelled after it starts.");
            }
            slot.setAvailable(true);
        } else if (!learnerOwns) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tutors should decline pending requests.");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        AppUser otherParticipant = learnerOwns ? booking.getTutor() : booking.getLearner();
        notifyUser(otherParticipant, "A tutoring session with " + user.getName() + " was cancelled.");
        return toBookingResponse(booking);
    }

    @Transactional
    public BookingResponse complete(AppUser tutor, Long bookingId) {
        requireRole(tutor, Role.TUTOR);
        SessionRequest booking = getBooking(bookingId);
        requireBookingTutor(tutor, booking);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only confirmed sessions can be completed.");
        }
        if (booking.getTimeSlot().getEndTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A session can be completed after its end time.");
        }
        booking.setStatus(BookingStatus.COMPLETED);
        notifyUser(booking.getLearner(), "Your tutoring session with " + tutor.getName() + " is marked completed.");
        return toBookingResponse(booking);
    }

    private SessionRequest getBooking(Long bookingId) {
        return bookings.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));
    }

    private BookingResponse toBookingResponse(SessionRequest booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getLearner().getId(),
                booking.getLearner().getName(),
                booking.getTutor().getId(),
                booking.getTutor().getName(),
                booking.getTimeSlot().getId(),
                booking.getTimeSlot().getStartTime(),
                booking.getTimeSlot().getEndTime(),
                booking.getTopic(),
                booking.getStatus(),
                booking.getCreatedAt());
    }

    private void notifyUser(AppUser user, String message) {
        notifications.save(new Notification(user, message));
    }

    private void requirePending(SessionRequest booking) {
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending requests can be answered.");
        }
    }

    private void requireBookingTutor(AppUser tutor, SessionRequest booking) {
        if (!booking.getTutor().getId().equals(tutor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the tutor for this session can manage it.");
        }
    }

    private void requireRole(AppUser user, Role role) {
        if (user.getRole() != role) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your account cannot perform this action.");
        }
    }
}
