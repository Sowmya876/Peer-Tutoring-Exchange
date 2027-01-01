package edu.sst.peertutoringexchange.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "Lab3TutorProfile")
@Table(name = "lab3_tutor_profiles")
public class TutorProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254, unique = true)
    private String email;

    @Column(nullable = false, length = 1000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "lab3_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @OrderColumn(name = "tag_order")
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> tags = new ArrayList<>();

    protected TutorProfile() { }

    public TutorProfile(String name, String email, String bio, List<String> tags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = new ArrayList<>(tags);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
    public List<String> getTags() { return tags; }
    public void replace(String name, String email, String bio, List<String> tags) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = new ArrayList<>(tags);
    }
}
