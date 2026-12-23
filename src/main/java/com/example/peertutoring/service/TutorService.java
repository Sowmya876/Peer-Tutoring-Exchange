package com.example.peertutoring.service;

import com.example.peertutoring.api.ApiDtos.ProfileRequest;
import com.example.peertutoring.api.ApiDtos.SlotResponse;
import com.example.peertutoring.api.ApiDtos.SlotRequest;
import com.example.peertutoring.api.ApiDtos.TutorResponse;
import com.example.peertutoring.model.AppUser;
import com.example.peertutoring.model.BookingStatus;
import com.example.peertutoring.model.Role;
import com.example.peertutoring.model.TimeSlot;
import com.example.peertutoring.model.TutorProfile;
import com.example.peertutoring.repository.SessionRequestRepository;
import com.example.peertutoring.repository.TimeSlotRepository;
import com.example.peertutoring.repository.TutorProfileRepository;
import com.example.peertutoring.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TutorService {
    private static final List<BookingStatus> ACTIVE_BOOKING_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final TutorProfileRepository profiles;
    private final TimeSlotRepository slots;
    private final SessionRequestRepository bookings;
    private final UserRepository users;

    public TutorService(
            TutorProfileRepository profiles,
            TimeSlotRepository slots,
            SessionRequestRepository bookings,
            UserRepository users) {
        this.profiles = profiles;
        this.slots = slots;
        this.bookings = bookings;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<TutorResponse> findTutors(String subject) {
        List<TutorProfile> results = subject == null || subject.isBlank()
                ? profiles.findAll()
                : profiles.findBySubjectsContainingIgnoreCase(subject.trim());
        return results.stream().map(this::toTutorResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorResponse getTutor(Long userId) {
        return toTutorResponse(getProfile(userId));
    }

    @Transactional(readOnly = true)
    public TutorResponse getMyProfile(AppUser user) {
        requireTutor(user);
        return profiles.findByUserId(user.getId())
                .map(this::toTutorResponse)
                .orElse(null);
    }

    @Transactional
    public TutorResponse saveMyProfile(AppUser user, ProfileRequest request) {
        requireTutor(user);
        TutorProfile profile = profiles.findByUserId(user.getId())
                .orElseGet(() -> new TutorProfile(user, "", ""));
        profile.setBio(request.bio().trim());
        profile.setSubjects(normalizeSubjects(request.subjects()));
        return toTutorResponse(profiles.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long tutorId) {
        getProfile(tutorId);
        return slots.findByTutorIdAndAvailableTrueOrderByStartTime(tutorId).stream()
                .filter(slot -> slot.getStartTime().isAfter(LocalDateTime.now()))
                .filter(slot -> !hasActiveBooking(slot))
                .map(this::toSlotResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getMySlots(AppUser tutor) {
        requireTutor(tutor);
        return slots.findByTutorIdOrderByStartTime(tutor.getId()).stream()
                .map(this::toSlotResponse)
                .toList();
    }

    @Transactional
    public SlotResponse createSlot(AppUser tutor, SlotRequest request) {
        requireTutor(tutor);
        getProfile(tutor.getId());
        AppUser lockedTutor = users.findByIdForUpdate(tutor.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor account not found."));
        LocalDateTime start = request.startTime();
        LocalDateTime end = request.endTime();
        if (!start.isAfter(LocalDateTime.now()) || !end.isAfter(start)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Choose a future start time and an end time after the start.");
        }
        boolean overlaps = slots.findByTutorIdOrderByStartTime(lockedTutor.getId()).stream()
                .anyMatch(existing -> start.isBefore(existing.getEndTime()) && end.isAfter(existing.getStartTime()));
        if (overlaps) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This slot overlaps another published slot.");
        }
        return toSlotResponse(slots.save(new TimeSlot(lockedTutor, start, end)));
    }

    @Transactional
    public void deleteSlot(AppUser tutor, Long slotId) {
        requireTutor(tutor);
        TimeSlot slot = slots.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Time slot not found."));
        if (!slot.getTutor().getId().equals(tutor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own time slots.");
        }
        if (!slot.isAvailable() || bookings.existsByTimeSlotId(slotId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A slot with booking history cannot be deleted.");
        }
        slots.delete(slot);
    }

    private TutorProfile getProfile(Long userId) {
        return profiles.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found."));
    }

    private TutorResponse toTutorResponse(TutorProfile profile) {
        return new TutorResponse(
                profile.getUser().getId(),
                profile.getUser().getName(),
                profile.getSubjects(),
                profile.getBio());
    }

    private SlotResponse toSlotResponse(TimeSlot slot) {
        return new SlotResponse(
                slot.getId(),
                slot.getTutor().getId(),
                slot.getTutor().getName(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.isAvailable() && !hasActiveBooking(slot));
    }

    private boolean hasActiveBooking(TimeSlot slot) {
        return bookings.existsByTimeSlotIdAndStatusIn(slot.getId(), ACTIVE_BOOKING_STATUSES);
    }

    private String normalizeSubjects(String subjects) {
        return List.of(subjects.split(",")).stream()
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .distinct()
                .collect(java.util.stream.Collectors.joining(", "));
    }

    private void requireTutor(AppUser user) {
        if (user.getRole() != Role.TUTOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This action is only available to tutors.");
        }
    }
}
