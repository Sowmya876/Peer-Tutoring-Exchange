package edu.sst.peertutoringexchange.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.AssertTrue;
import java.util.List;

public class TutoringOfferPatchRequest {
    private String title;
    private String topic;
    private String learnerLevel;
    private List<String> tags;
    private Integer ownerId;
    private boolean titleSupplied;
    private boolean topicSupplied;
    private boolean learnerLevelSupplied;
    private boolean tagsSupplied;
    private boolean ownerIdSupplied;

    @JsonSetter("title") public void setTitle(String value) { titleSupplied = true; title = value; }
    @JsonSetter("topic") public void setTopic(String value) { topicSupplied = true; topic = value; }
    @JsonSetter("learnerLevel") public void setLearnerLevel(String value) { learnerLevelSupplied = true; learnerLevel = value; }
    @JsonSetter("tags") public void setTags(List<String> value) { tagsSupplied = true; tags = value; }
    @JsonSetter("ownerId") public void setOwnerId(Integer value) { ownerIdSupplied = true; ownerId = value; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public String getLearnerLevel() { return learnerLevel; }
    public List<String> getTags() { return tags; }
    public Integer getOwnerId() { return ownerId; }
    @JsonIgnore public boolean isTitleSupplied() { return titleSupplied; }
    @JsonIgnore public boolean isTopicSupplied() { return topicSupplied; }
    @JsonIgnore public boolean isLearnerLevelSupplied() { return learnerLevelSupplied; }
    @JsonIgnore public boolean isTagsSupplied() { return tagsSupplied; }
    @JsonIgnore public boolean isOwnerIdSupplied() { return ownerIdSupplied; }

    @AssertTrue(message = "must be nonblank and 2 to 100 characters after trimming")
    public boolean isTitleValid() { return !titleSupplied || valid(title, 2, 100); }
    @AssertTrue(message = "must be nonblank and 5 to 1000 characters after trimming")
    public boolean isTopicValid() { return !topicSupplied || valid(topic, 5, 1000); }
    @AssertTrue(message = "must be nonblank and 5 to 1000 characters after trimming")
    public boolean isLearnerLevelValid() { return !learnerLevelSupplied || valid(learnerLevel, 5, 1000); }
    @AssertTrue(message = "must contain at most 10 nonblank tags of 1 to 40 characters")
    public boolean isTagsValid() {
        return !tagsSupplied || tags != null && tags.size() <= 10
                && tags.stream().allMatch(tag -> valid(tag, 1, 40));
    }
    @AssertTrue(message = "must be a positive integer")
    public boolean isOwnerIdValid() { return !ownerIdSupplied || ownerId != null && ownerId > 0; }

    private boolean valid(String value, int min, int max) {
        if (value == null || value.isBlank()) return false;
        int length = value.trim().length();
        return length >= min && length <= max;
    }
}
