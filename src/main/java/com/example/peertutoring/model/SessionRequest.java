package com.example.peertutoring.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "session_requests")
public class SessionRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "learner_id", nullable = false)
    private AppUser learner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tutor_id", nullable = false)
    private AppUser tutor;

    @ManyToOne(optional = false)
    @JoinColumn(name = "time_slot_id", nullable = false)
    private TimeSlot timeSlot;

    @Column(nullable = false, length = 300)
    private String topic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected SessionRequest() {
    }

    public SessionRequest(AppUser learner, AppUser tutor, TimeSlot timeSlot, String topic) {
        this.learner = learner;
        this.tutor = tutor;
        this.timeSlot = timeSlot;
        this.topic = topic;
    }

    public Long getId() { return id; }
    public AppUser getLearner() { return learner; }
    public AppUser getTutor() { return tutor; }
    public TimeSlot getTimeSlot() { return timeSlot; }
    public String getTopic() { return topic; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
