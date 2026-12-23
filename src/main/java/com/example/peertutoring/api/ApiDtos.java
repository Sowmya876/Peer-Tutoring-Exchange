package com.example.peertutoring.api;

import com.example.peertutoring.model.BookingStatus;
import com.example.peertutoring.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull Role role) {
    }

    public record ProfileRequest(
            @NotBlank @Size(max = 1000) String bio,
            @NotBlank @Size(max = 500) String subjects) {
    }

    public record SlotRequest(@NotNull LocalDateTime startTime, @NotNull LocalDateTime endTime) {
    }

    public record BookingRequest(
            @NotNull Long timeSlotId,
            @NotBlank @Size(max = 300) String topic) {
    }

    public record UserResponse(Long id, String name, String email, Role role) {
    }

    public record TutorResponse(Long userId, String name, String subjects, String bio) {
    }

    public record SlotResponse(
            Long id, Long tutorId, String tutorName, LocalDateTime startTime, LocalDateTime endTime, boolean available) {
    }

    public record BookingResponse(
            Long id,
            Long learnerId,
            String learnerName,
            Long tutorId,
            String tutorName,
            Long timeSlotId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String topic,
            BookingStatus status,
            LocalDateTime createdAt) {
    }

    public record NotificationResponse(Long id, String message, LocalDateTime createdAt, boolean read) {
    }

    public record CsrfResponse(String token) {
    }
}
