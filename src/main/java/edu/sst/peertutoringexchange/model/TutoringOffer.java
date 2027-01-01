package edu.sst.peertutoringexchange.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "TutoringOffer")
@Table(name = "lab3_tutoring_offers")
public class TutoringOffer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 1000)
    private String topic;

    @Column(nullable = false, length = 1000)
    private String learnerLevel;

    @ElementCollection
    @CollectionTable(name = "lab3_offer_tags", joinColumns = @JoinColumn(name = "offer_id"))
    @OrderColumn(name = "tag_order")
    @Column(name = "tag", nullable = false, length = 40)
    private List<String> tags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    protected TutoringOffer() { }

    public TutoringOffer(String title, String topic, String learnerLevel, List<String> tags, TutorProfile owner) {
        this.title = title;
        this.topic = topic;
        this.learnerLevel = learnerLevel;
        this.tags = new ArrayList<>(tags);
        this.owner = owner;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public String getLearnerLevel() { return learnerLevel; }
    public List<String> getTags() { return tags; }
    public TutorProfile getOwner() { return owner; }
    public void replace(String title, String topic, String learnerLevel, List<String> tags, TutorProfile owner) {
        this.title = title;
        this.topic = topic;
        this.learnerLevel = learnerLevel;
        this.tags = new ArrayList<>(tags);
        this.owner = owner;
    }
}
