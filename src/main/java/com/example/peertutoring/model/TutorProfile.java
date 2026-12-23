package com.example.peertutoring.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tutor_profiles")
public class TutorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private AppUser user;

    @Column(length = 1000)
    private String bio;

    @Column(nullable = false, length = 500)
    private String subjects;

    protected TutorProfile() {
    }

    public TutorProfile(AppUser user, String bio, String subjects) {
        this.user = user;
        this.bio = bio;
        this.subjects = subjects;
    }

    public Long getId() { return id; }
    public AppUser getUser() { return user; }
    public String getBio() { return bio; }
    public String getSubjects() { return subjects; }
    public void setBio(String bio) { this.bio = bio; }
    public void setSubjects(String subjects) { this.subjects = subjects; }
}
