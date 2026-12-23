package com.example.peertutoring.api;

import com.example.peertutoring.api.ApiDtos.BookingRequest;
import com.example.peertutoring.api.ApiDtos.BookingResponse;
import com.example.peertutoring.api.ApiDtos.CsrfResponse;
import com.example.peertutoring.api.ApiDtos.NotificationResponse;
import com.example.peertutoring.api.ApiDtos.ProfileRequest;
import com.example.peertutoring.api.ApiDtos.RegisterRequest;
import com.example.peertutoring.api.ApiDtos.SlotRequest;
import com.example.peertutoring.api.ApiDtos.SlotResponse;
import com.example.peertutoring.api.ApiDtos.TutorResponse;
import com.example.peertutoring.api.ApiDtos.UserResponse;
import com.example.peertutoring.model.AppUser;
import com.example.peertutoring.model.Notification;
import com.example.peertutoring.repository.NotificationRepository;
import com.example.peertutoring.service.AccountService;
import com.example.peertutoring.service.BookingService;
import com.example.peertutoring.service.TutorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final AccountService accounts;
    private final TutorService tutors;
    private final BookingService bookings;
    private final NotificationRepository notifications;

    public ApiController(
            AccountService accounts,
            TutorService tutors,
            BookingService bookings,
            NotificationRepository notifications) {
        this.accounts = accounts;
        this.tutors = tutors;
        this.bookings = bookings;
        this.notifications = notifications;
    }

    @GetMapping("/csrf")
    public CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getToken());
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return accounts.register(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserDetails principal) {
        AppUser user = currentUser(principal);
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @GetMapping("/tutors")
    public List<TutorResponse> findTutors(@RequestParam(required = false) String subject) {
        return tutors.findTutors(subject);
    }

    @GetMapping("/tutors/{userId}")
    public TutorResponse getTutor(@PathVariable Long userId) {
        return tutors.getTutor(userId);
    }

    @GetMapping("/tutors/{userId}/slots")
    public List<SlotResponse> getAvailableSlots(@PathVariable Long userId) {
        return tutors.getAvailableSlots(userId);
    }

    @GetMapping("/profile")
    public TutorResponse myProfile(@AuthenticationPrincipal UserDetails principal) {
        return tutors.getMyProfile(currentUser(principal));
    }

    @PutMapping("/profile")
    public TutorResponse saveProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody ProfileRequest request) {
        return tutors.saveMyProfile(currentUser(principal), request);
    }

    @GetMapping("/slots")
    public List<SlotResponse> mySlots(@AuthenticationPrincipal UserDetails principal) {
        return tutors.getMySlots(currentUser(principal));
    }

    @PostMapping("/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotResponse createSlot(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody SlotRequest request) {
        return tutors.createSlot(currentUser(principal), request);
    }

    @DeleteMapping("/slots/{slotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSlot(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long slotId) {
        tutors.deleteSlot(currentUser(principal), slotId);
    }

    @GetMapping("/bookings")
    public List<BookingResponse> myBookings(@AuthenticationPrincipal UserDetails principal) {
        return bookings.getMyBookings(currentUser(principal));
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse requestBooking(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody BookingRequest request) {
        return bookings.requestSession(currentUser(principal), request);
    }

    @PostMapping("/bookings/{bookingId}/accept")
    public BookingResponse accept(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long bookingId) {
        return bookings.accept(currentUser(principal), bookingId);
    }

    @PostMapping("/bookings/{bookingId}/decline")
    public BookingResponse decline(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long bookingId) {
        return bookings.decline(currentUser(principal), bookingId);
    }

    @PostMapping("/bookings/{bookingId}/cancel")
    public BookingResponse cancel(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long bookingId) {
        return bookings.cancel(currentUser(principal), bookingId);
    }

    @PostMapping("/bookings/{bookingId}/complete")
    public BookingResponse complete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long bookingId) {
        return bookings.complete(currentUser(principal), bookingId);
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> myNotifications(@AuthenticationPrincipal UserDetails principal) {
        return notifications.findByUserIdOrderByCreatedAtDesc(currentUser(principal).getId()).stream()
                .map(this::toNotificationResponse)
                .toList();
    }

    @PatchMapping("/notifications/{notificationId}/read")
    public NotificationResponse markNotificationRead(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long notificationId) {
        AppUser user = currentUser(principal);
        Notification notification = notifications.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found."));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own notifications.");
        }
        notification.setRead(true);
        return toNotificationResponse(notification);
    }

    private AppUser currentUser(UserDetails principal) {
        return accounts.getByEmail(principal.getUsername());
    }

    private NotificationResponse toNotificationResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isRead());
    }
}
